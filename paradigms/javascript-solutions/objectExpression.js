function Operation(operatorSymbol, ...operands) {
    this.operatorSymbol = operatorSymbol;
    this.operands = operands;
}

Operation.prototype = {
    evaluate(x, y, z) {
        return this.evaluateFunction(...this.operands.map(op => op.evaluate(x, y, z)));
    }, 
    toString() {
        return `${this.operands.join(' ')} ${this.operatorSymbol}`;
    }, 
    prefix() {
        return `(${this.operatorSymbol} ${this.operands.map(op => op.prefix()).join(' ')})`;
    },
    postfix() {
        return `(${this.operands.map(op => op.postfix()).join(' ')} ${this.operatorSymbol})`;
    },
    diff(variable) {
        return this.diffFunction(variable, ...this.operands);
    }
}

function Const(value) {
    this.value = value;
}

Const.prototype = {
    evaluate() {
        return this.value;
    },
    toString() {
        return this.value.toString();
    },
    prefix() {
        return this.value.toString();
    },
    postfix() {
        return this.value.toString();
    },
    diff() {
        return ZERO;
    }
}

const ONE = new Const(1);
const ZERO = new Const(0);
const TWO = new Const(2);
const THREE = new Const(3);

function Variable(value) {
    this.value = value;
}

Variable.prototype = {
    evaluate(x, y, z) {
        return {x, y, z}[this.value];
    },
    toString() {
        return this.value;
    },
    prefix() {
        return this.value;
    },
    postfix() {
        return this.value;
    },
    diff(variable) {
        if (this.value === variable) {
            return ONE;
        } else {
            return ZERO;
        }
    }
}

function createOperator(symbol, evaluateFunction, diffFunction) {
    function Operator(...operands) {
        Operation.call(this, symbol, ...operands);
    }
    Operator.prototype = Object.create(Operation.prototype, {
        evaluateFunction: {value: evaluateFunction},
        diffFunction: {value: diffFunction}
    });
    return Operator;
}

const Add = createOperator(
    '+', 
    (a, b) => a + b, 
    (variable, a, b) => new Add(a.diff(variable), b.diff(variable))
);

const Subtract = createOperator(
    '-', 
    (a, b) => a - b, 
    (variable, a, b) => new Subtract(a.diff(variable), b.diff(variable))
);

const Multiply = createOperator(
    '*', 
    (a, b) => a * b, 
    (variable, a, b) => new Add(
        new Multiply(a.diff(variable), b),
        new Multiply(a, b.diff(variable))
    )
);

const Divide = createOperator(
    '/', 
    (a, b) => a / b, 
    (variable, a, b) => new Divide(
        new Subtract(
            new Multiply(a.diff(variable), b),
            new Multiply(a, b.diff(variable))
        ),
        new Multiply(b, b)
    )
);

const Negate = createOperator(
    'negate', 
    a => -a, 
    (variable, a) => new Negate(a.diff(variable))
);

const Clamp = createOperator(
    'clamp', 
    (x, min, max) => x < min ? min : x > max ? max : x, 
    (variable, x, min, max) => new Clamp(
        x.diff(variable),
        min.diff(variable),
        max.diff(variable)
    )
);

const SumCb = createOperator(
    'sumCb',
    (...args) => args.reduce((sum, arg) => sum + Math.pow(arg, 3), 0),
    (variable, ...args) => {
        return args.reduce((sum, arg) =>
            new Add(sum, new Multiply(new Multiply(THREE, new Pow(arg, new Const(2))), arg.diff(variable))), ZERO
        );
    }
);

const Pow = createOperator(
    '^',
    (a, b) => Math.pow(a, b),
    (variable, a, b) => { 
        return new Multiply(new Multiply(b, new Pow(a, new Subtract(b, ONE))), a.diff(variable));
    }
);

function createNormalOperator(n) {
    function NormalOperator(...args) {
        Operation.call(this, `normal${n}`, ...args);
        this.args = args;
    }

    NormalOperator.prototype = Object.create(Operation.prototype);
    NormalOperator.prototype.evaluateFunction = (...args) => {
        const sumSquares = args.reduce((sum, arg) => sum + arg ** 2, 0);
        return Math.exp(-sumSquares / 2) / (2 * Math.PI) ** (n / 2);
    };

    NormalOperator.prototype.diffFunction = (variable, ...args) => {
        const normalValue = new NormalOperator(...args);
        return args.reduce((sum, arg) => {
            const term = new Multiply(new Negate(arg), normalValue);
            return new Add(sum, new Multiply(term, arg.diff(variable)));
        }, ZERO);
    };

    NormalOperator.prototype.evaluate = function(x, y, z) {
        return this.evaluateFunction(...this.args.map(arg => arg.evaluate(x, y, z)));
    };

    return NormalOperator;
}

const NumsOfArgs = [1, 2, 3, 4, 5].map(n => createNormalOperator(n));
const [Normal1, Normal2, Normal3, Normal4, Normal5] = NumsOfArgs;

const Rmc = createOperator(
    'rmc',
    (...args) => { 
        const sum = args.reduce((sum, arg) => sum + Math.pow(arg, 3), 0);
        return Math.cbrt(sum / args.length);
    },
    (variable, ...args) => {
        const argsLength = new Const(args.length);
        const NEGATE_TWO_THIRDS = new Divide(new Const(-2), THREE);
        const sumCubes = new SumCb(...args);
        const midCube = new Divide(sumCubes, argsLength);
        const powPart = new Pow(midCube, NEGATE_TWO_THIRDS);

        const sumCubesDiff = args.reduce((sum, arg) => {
            const argSquare = new Pow(arg, TWO);
            const argDiff = arg.diff(variable);
            return new Add(sum, new Multiply(THREE, new Multiply(argSquare, argDiff)));
        }, ZERO);

        const derivativePart = new Divide(sumCubesDiff, argsLength);
        return new Divide(new Multiply(powPart, derivativePart), THREE); 
    }
);

const OPERATORS = new Map([
    ["+", {constructor: Add, arity: 2}],
    ["-", {constructor: Subtract, arity: 2}],
    ["*", {constructor: Multiply, arity: 2}],
    ["/", {constructor: Divide, arity: 2}],
    ["negate", {constructor: Negate, arity: 1}],
    ["clamp", {constructor: Clamp, arity: 3}],
    ["sumCb", {constructor: SumCb, arity: 0}],
    ['^', {constructor: Pow, arity: 2}],
    ['normal1', {constructor: Normal1 , arity: 1}],
    ['normal2', {constructor: Normal2, arity: 2}],
    ['normal3', {constructor: Normal3, arity: 3}],
    ['normal4', {constructor: Normal4, arity: 4}],
    ['normal5', {constructor: Normal5, arity: 5}],
    ['rmc', {constructor: Rmc, arity: 0}]
]);

function GlobalError(message, index) {
    this.message = message;
    this.index = index;
}
GlobalError.prototype = Object.create(Error.prototype);

function createError(name, ExpressionError = GlobalError) {
    function ErrorType(message, index) {
        ExpressionError.call(this, message, index);
    }
    ErrorType.prototype = Object.create(ExpressionError.prototype);
    return ErrorType;
}

const errors = {};
['BracketsError', 'UnexpectedTokenError', 'OperationError', 'EmptyExpressionError', 'UnknownVariableError'].forEach(name => errors[name] = createError(name));

const {
    BracketsError,
    UnexpectedTokenError, 
    OperationError,
    EmptyExpressionError,
    UnknownVariableError
} = errors;

function parse(expression) {
    const stack = [];
    const tokens = expression.trim().split(/\s+/);

    for (const token of tokens) {
        if (OPERATORS.has(token)) {
            const {constructor, arity} = OPERATORS.get(token);
            stack.push(new constructor(...stack.splice(-arity)));
        } else {
            stack.push(["x", "y", "z"].includes(token) ? new Variable(token) : new Const(parseInt(token)));
        }
    }
    return stack.pop();
}

function parseExpression(expression, isPrefix) {
    const tokens = expression.match(/\(|\)|[^\s()]+/g) || [];
    let index = 0;

    if (tokens.length === 0) {
        throw new EmptyExpressionError("Empty expression", 0);
    }

    function parseToken() {
        const token = tokens[index++];

        if (token === '(') {
            if (index >= tokens.length) {
                throw new BracketsError("Missing closing bracket", index - 1);
            }

            if (tokens[index] === ')') {
                throw new OperationError("Empty operation", index);
            }

            let operator, operands;

            if (isPrefix) {
                operator = tokens[index++];

                if (operator === ')') {
                    throw new OperationError("Missing operator", index - 1);
                }
                if (!OPERATORS.has(operator)) {
                    throw new OperationError(`Unknown operator '${operator}'`, index - 1);
                }

                operands = parseOperands(operator);
            } else {
                operands = parseOperands();

                if (tokens[index] === ')') {
                    throw new OperationError("Missing operator", index);
                }

                operator = tokens[index++];

                if (!OPERATORS.has(operator)) {
                    throw new OperationError(`Unknown operator '${operator}'`, index - 1);
                }
            }

            const entry = OPERATORS.get(operator);
            if (!entry) {
                throw new OperationError(`Unknown operator '${operator}'`, index - 1);
            }

            if (entry.arity > 0 && operands.length !== entry.arity) {
                throw new OperationError(
                    `Operator '${operator}' expects ${entry.arity} operands, got ${operands.length}`,
                    index
                );
            }

            if (tokens[index++] !== ')') {
                throw new BracketsError(`Missing closing bracket for operator '${operator}'`, index);
            }

            return new entry.constructor(...operands);
        }

        if (!isNaN(token)) {
            return new Const(parseInt(token));
        }

        if (["x", "y", "z"].includes(token)) {
            return new Variable(token);
        } else {
            throw new UnknownVariableError(`Unknown variable '${token}'`, index - 1);
        }
    }

    function parseOperands(operator = null) {
        const operands = [];
        const entry = operator && OPERATORS.get(operator);

        if (isPrefix && entry && entry.arity > 0) {
            for (let i = 0; i < entry.arity; i++) {
                operands.push(parseToken());
            }
        } else {
            while (index < tokens.length && !OPERATORS.has(tokens[index]) && tokens[index] !== ')') {
                operands.push(parseToken());
            }
        }
        return operands;
    }

    const result = parseToken();
    if (index < tokens.length) {
        throw new UnexpectedTokenError('Extra tokens at the end of expression', index);
    }
    return result;
}

function parsePrefix(expression) {
    return parseExpression(expression, true);
}

function parsePostfix(expression) {
    return parseExpression(expression, false);
}

/*
TypeError: Cannot read property 'arity' of undefined
(x 1)           | Variable op (1 args)     : TypeError: Cannot read property 'arity' of undefined
(x 1 2)         | Variable op (2 args)     : TypeError: Cannot read property 'arity' of undefined
(0)             | Const op (0 args)        : TypeError: Cannot read property 'arity' of undefined
(0 1)           | Const op (1 args)        : TypeError: Cannot read property 'arity' of undefined

 */
