#ifndef UTILS_H
#define UTILS_H

#include "RBtree.h"
#include "context.h"

int release_context(Context* context, int error_code);

rbtree_node* create_node(size_t key);
int rbtree_insert(Context* context, size_t key);
void rbtree_replace(Context* context, rbtree_node* pivot, rbtree_node* child);
void rbtree_rotate_left(Context* context, rbtree_node* x);
void rbtree_rotate_right(Context* context, rbtree_node* x);
void rbtree_free(rbtree_node* x);

#endif
