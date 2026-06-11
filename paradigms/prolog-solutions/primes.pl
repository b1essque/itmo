prime(N) :-
	N > 1,
	\+ composite(N).

composite(N) :-
	N > 3,
	has_divisor(N, 2).

has_divisor(N, D) :-
	D * D =< N,
	(N mod D =:= 0;
	next_divisor(D, D2),
	has_divisor(N, D2)).

prime_divisors(1, []).
prime_divisors(N, [N], _) :- prime(N), !.

prime_divisors(N, Divisors) :-
	N > 1,
	prime_divisors(N, Divisors, 2), !.

prime_divisors(N, [D | Rest], D) :-
	prime(D), 
	0 is mod(N, D),
	Divided is N / D, prime_divisors(Divided, Rest, D).

prime_divisors(N, D, Divisor) :- 
	Next is Divisor + 1, 
	prime_divisors(N, D, Next).

next_divisor(2, 3) :- !.
next_divisor(D, D2) :-
	D2 is D + 2.

unique([], []).
unique([H | T], R) :-
	member(H, T), !,
	unique(T, R).
unique([H | T], [H | R]) :-
	unique(T, R).

count(1, 0).
count(N, M) :-
	N > 1,
	prime_divisors(N, D),
	unique(D, U),
	length(U, M).
	