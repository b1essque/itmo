#ifndef CONTEXT_H
#define CONTEXT_H

#include <graphviz/cgraph.h>

#include <stdio.h>

typedef struct rbtree_node rbtree_node;

typedef struct
{
	FILE* input_file;
	FILE* output_file;
	Agraph_t* graph;
	rbtree_node* root;
	int elvl;
} Context;

#endif
