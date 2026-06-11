#include "RBtree.h"

#include <stdio.h>
#include <stdlib.h>

int main(int argc, char* argv[])
{
	if (argc != 3)
	{
		fprintf(stderr, "Usage: %s <in.dot> <out.dot>\n", argv[0]);
		return EXIT_FAILURE;
	}

	return tree_create(argv[1], argv[2]);
}
