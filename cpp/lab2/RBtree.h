#ifndef RBTREE_H
#define RBTREE_H

#include <stdio.h>

#ifdef BUILT_DLL
#define DLL_EXPORT __declspec(dllexport)
#else
#define DLL_EXPORT
#endif

typedef enum
{
	SUCCESS = 0,
	ERROR_CANNOT_OPEN_FILE = 1,
	ERROR_CANNOT_READ_FROM_FILE = 2,
	ERROR_OUT_OF_MEMORY = 3,
	ERROR_INCORRECT_NUMBER_OF_ARGUMENTS = 4,
	ERROR_WRITE_TO_FILE = 5,
	ERROR_NODE = 6,
	ERROR_INVALID_KEY = 7,
	ERROR_IN_PROGRAM = 8
} rbtree_error;

typedef enum
{
	RED,
	BLACK
} rbtree_colors;

typedef struct rbtree_node
{
	struct rbtree_node *parent, *left, *right;
	rbtree_colors color;
	size_t key;
} rbtree_node;

DLL_EXPORT rbtree_error tree_create(const char* input_file, const char* output_file);

#endif
