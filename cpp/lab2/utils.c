#include "utils.h"

#include <stdbool.h>
#include <stdlib.h>

rbtree_node* create_node(size_t key)
{
	rbtree_node* newNode = (rbtree_node*)malloc(sizeof(rbtree_node));
	if (!newNode)
		return NULL;
	newNode->key = key;
	newNode->color = RED;
	newNode->parent = NULL;
	newNode->left = NULL;
	newNode->right = NULL;
	return newNode;
}

static const char* error_message_table[9] = {
	[SUCCESS] = "",
	[ERROR_CANNOT_OPEN_FILE] = "cannot open file",
	[ERROR_CANNOT_READ_FROM_FILE] = "cannot read from file",
	[ERROR_OUT_OF_MEMORY] = "out of memory",
	[ERROR_INCORRECT_NUMBER_OF_ARGUMENTS] = "incorrect number of arguments",
	[ERROR_WRITE_TO_FILE] = "file write error",
	[ERROR_NODE] = "error_node",
	[ERROR_INVALID_KEY] = "error invalid key",
	[ERROR_IN_PROGRAM] = "error occure in program"
};

int release_context(Context* context, int error_code)
{
	if (context->input_file)
		fclose(context->input_file);
	if (context->output_file)
		fclose(context->output_file);
	if (context->graph)
		agclose(context->graph);
	if (context->root)
		rbtree_free(context->root);

	if (error_code != SUCCESS)
		fprintf(stderr, "Error: %s\n", error_message_table[error_code]);

	return error_code == SUCCESS ? SUCCESS : EXIT_FAILURE;
}

static int rbtree_fix_insertion(Context* context, rbtree_node* node)
{
	if (node == context->root)
	{
		node->color = BLACK;
		return SUCCESS;
	}

	while (node != context->root && node->parent->color == RED)
	{
		rbtree_node* parent = node->parent;
		rbtree_node* grandparent = parent->parent;
		bool parent_is_left = (parent == grandparent->left);
		rbtree_node* uncle;
		if (parent_is_left)
			uncle = grandparent->right;
		else
			uncle = grandparent->left;

		if (uncle && uncle->color == RED)
		{
			parent->color = BLACK;
			uncle->color = BLACK;
			grandparent->color = RED;
			node = grandparent;
		}
		else
		{
			if ((parent_is_left && node == parent->right) || (!parent_is_left && node == parent->left))
			{
				node = parent;
				if (parent_is_left)
					rbtree_rotate_left(context, node);
				else
					rbtree_rotate_right(context, node);
				parent = node->parent;
				grandparent = parent->parent;
			}

			parent->color = BLACK;
			grandparent->color = RED;
			if (parent_is_left)
				rbtree_rotate_right(context, grandparent);
			else
				rbtree_rotate_left(context, grandparent);
		}
	}

	context->root->color = BLACK;
	return SUCCESS;
}

int rbtree_insert(Context* context, size_t key)
{
	rbtree_node* new_node = create_node(key);
	if (!new_node)
	{
		context->elvl = 1;
		return ERROR_OUT_OF_MEMORY;
	}

	if (context->root == NULL)
	{
		context->root = new_node;
		new_node->color = BLACK;
		return SUCCESS;
	}

	rbtree_node* curr_node = context->root;
	rbtree_node* parent_node = NULL;

	while (curr_node != NULL)
	{
		parent_node = curr_node;
		if (curr_node->key < new_node->key)
			curr_node = curr_node->right;
		else
			curr_node = curr_node->left;
	}
	new_node->parent = parent_node;

	if (parent_node->key < new_node->key)
		parent_node->right = new_node;
	else
		parent_node->left = new_node;

	rbtree_fix_insertion(context, new_node);
	return SUCCESS;
}

void rbtree_replace(Context* context, rbtree_node* pivot, rbtree_node* child)
{
	rbtree_node* parent = pivot->parent;
	child->parent = parent;
	if (parent == NULL)
		context->root = child;
	else if (pivot == parent->left)
		parent->left = child;
	else
		parent->right = child;
}

void rbtree_rotate_left(Context* context, rbtree_node* pivot)
{
	rbtree_node* child = pivot->right;
	rbtree_node* child_left = child->left;

	pivot->right = child_left;
	if (child_left != NULL)
		child_left->parent = pivot;

	rbtree_replace(context, pivot, child);

	child->left = pivot;
	pivot->parent = child;
}

void rbtree_rotate_right(Context* context, rbtree_node* pivot)
{
	rbtree_node* child = pivot->left;
	rbtree_node* child_right = child->right;

	pivot->left = child_right;
	if (child_right != NULL)
		child_right->parent = pivot;

	rbtree_replace(context, pivot, child);

	child->right = pivot;
	pivot->parent = child;
}
