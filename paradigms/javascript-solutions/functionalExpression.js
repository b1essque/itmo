function binaryOperation(func) { 
    return (a, b) => (x, y, z, t) => func(a(x, y, z, t), b ? b(x, y, z, t) : undefined);
}

function unaryOperation(func) {
    return (a) => (x, y, z, t) => func(a(x, y, z, t));
}

const add = binaryOperation((a, b) => a + b);
const subtract = binaryOperation((a, b) => a - b);
const multiply = binaryOperation((a, b) => a * b);
const divide = binaryOperation((a, b) => a / b);
const negate = unaryOperation((a) => -a);
const sinh = unaryOperation(Math.sinh);
const cosh = unaryOperation(Math.cosh);

function tau() {
  return 2 * Math.PI;
}

function phi() {
  return (1 + Math.sqrt(5)) / 2;
}

function cnst(value) {
  return function () {
    return value;
  };
}

function variable(name) {
    return (x, y, z, t) => ({x, y, z, t}[name]);
}

const BINARY_OPERATORS = new Map([
  ["+", add],
  ["-", subtract],
  ["*", multiply],
  ["/", divide]
]);

const UNARY_OPERATORS = new Map([
  ["negate", negate],
  ["sinh", sinh],
  ["cosh", cosh]
]);

function parse(expression) {
  let stack = [];
  expression.trim().split(/\s+/).forEach(token => {

      if (["x", "y", "z", "t"].includes(token)) {
          stack.push(variable(token));
      } else if (!isNaN(token)) {
          stack.push(cnst(parseInt(token)));
      } else if (token === "phi") {
          stack.push(cnst(phi()));
      } else if (token === "tau") {
          stack.push(cnst(tau()));
      } else if (BINARY_OPERATORS.has(token)) {
          let b = stack.pop();
          let a = stack.pop();
          stack.push(BINARY_OPERATORS.get(token)(a, b));
      } else if (UNARY_OPERATORS.has(token)) {
          let a = stack.pop();
          stack.push(UNARY_OPERATORS.get(token)(a));
      }
  });
  return stack.pop();
}