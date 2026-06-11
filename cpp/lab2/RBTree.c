#include "context.h"
#include "utils.h"

#include <stdlib.h>

static void tree_write(Agraph_t* graph, rbtree_node* node)
{
	if (node == NULL)
		return;

	char buffer[32];

	sprintf(buffer, "%zu", node->key);
	Agnode_t* gnode = agnode(graph, buffer, 1);
	agsafeset(gnode, "color", node->color == RED ? "red" : "black", "");

	if (node->left != NULL)
	{
		sprintf(buffer, "%zu", node->left->key);
		Agnode_t* child = agnode(graph, buffer, 1);
		agedge(graph, gnode, child, NULL, 1);
	}
	if (node->right != NULL)
	{
		sprintf(buffer, "%zu", node->right->key);
		Agnode_t* child = agnode(graph, buffer, 1);
		agedge(graph, gnode, child, NULL, 1);
	}

	tree_write(graph, node->left);
	tree_write(graph, node->right);
}

void rbtree_free(rbtree_node* node)
{
	if (node == NULL)
		return;
	rbtree_free(node->left);
	rbtree_free(node->right);
	free(node);
}

static int graph_read(Context* context, const char* input_file)
{
	context->input_file = fopen(input_file, "r");
	if (!context->input_file)
		return ERROR_CANNOT_OPEN_FILE;

	context->graph = agread(context->input_file, NULL);

	if (!context->graph)
		return ERROR_CANNOT_READ_FROM_FILE;

	return SUCCESS;
}

static void tree_build(Context* context, Agraph_t* graph)
{
	context->elvl = 0;
	for (Agnode_t* node = agfstnode(graph); node; node = agnxtnode(graph, node))
	{
		char* key_str = agnameof(node);
		char* endptr;
		long new_key = strtol(key_str, &endptr, 10);
		if (*endptr == '\0')
		{
			if (rbtree_insert(context, (size_t)new_key) != SUCCESS)
			{
				context->elvl = 1;
			}
		}
		else
		{
			fprintf(stderr, "Invalid key: '%s'\n", key_str);
			context->elvl = 1;
		}
	}
}

static int tree_write_to_file(Context* context, const char* output_file)
{
	Agdesc_t desc = { .directed = agisdirected(context->graph) };
	Agraph_t* out_graph = agopen("g", desc, NULL);
	if (!out_graph)
		return ERROR_OUT_OF_MEMORY;

	tree_write(out_graph, context->root);

	context->output_file = fopen(output_file, "w");
	if (!context->output_file)
	{
		agclose(out_graph);
		return ERROR_CANNOT_OPEN_FILE;
	}

	if (agwrite(out_graph, context->output_file) == -1)
	{
		agclose(out_graph);
		return ERROR_WRITE_TO_FILE;
	}

	fclose(context->output_file);
	context->output_file = NULL;
	agclose(out_graph);
	return SUCCESS;
}

rbtree_error tree_create(const char* input_file, const char* output_file)
{
	Context context;
	memset(&context, 0, sizeof(Context));
	context.root = NULL;

	int result = graph_read(&context, input_file);
	if (result != SUCCESS)
		return release_context(&context, result);

	tree_build(&context, context.graph);

	if (context.elvl == 1)
		return release_context(&context, ERROR_IN_PROGRAM);

	result = tree_write_to_file(&context, output_file);

	return release_context(&context, result);
}
