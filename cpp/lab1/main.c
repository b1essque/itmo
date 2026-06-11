#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define EXIT_SUCCESS 0
#define EXIT_FAILURE 1

#define ERROR_CANNOT_OPEN_FILE 1
#define ERROR_INVALID_DATA 2
#define ERROR_OUT_OF_MEMORY 3
#define ERROR_INCORRECT_NUMBER_OF_ARGUMENTS 4
#define ERROR_WRITE_TO_FILE 5
#define NO_SOLUTION 6

static const double EPSILON = 1e-9;

typedef struct
{
	FILE *input_file;
	FILE *output_file;
	double *matrix;
	double *expanded_matrix;
	size_t W;
	size_t H;
	char *output_filename;
	int same_file;
} Context;

static char *error_message_table[] = {
	"",
	"cannot open file",
	"invalid data",
	"out of memory",
	"incorrect number of arguments",
	"file write error",
	"no solution"
};

static int release_context(Context *context, int error_code)
{
	if (context->matrix)
		free(context->matrix);
	if (context->expanded_matrix)
		free(context->expanded_matrix);
	if (context->input_file)
		fclose(context->input_file);
	if (context->output_file && !context->same_file)
		fclose(context->output_file);
	if (error_code != EXIT_SUCCESS && error_code != NO_SOLUTION)
		fprintf(stderr, "Error: %s\n", error_message_table[error_code]);
	return error_code == EXIT_SUCCESS ? EXIT_SUCCESS : EXIT_FAILURE;
}

static int read_matrix(Context *context)
{
	if (fscanf(context->input_file, "%zu %zu", &context->W, &context->H) != 2)
	{
		return ERROR_INVALID_DATA;
	}

	context->matrix = (double *)malloc(context->H * context->W * sizeof(double));
	if (!context->matrix)
	{
		return ERROR_OUT_OF_MEMORY;
	}

	for (size_t i = 0; i < context->H; i++)
	{
		for (size_t j = 0; j < context->W; j++)
		{
			if (fscanf(context->input_file, "%lf", &context->matrix[i * context->W + j]) != 1)
			{
				free(context->matrix);
				return ERROR_INVALID_DATA;
			}
		}
	}

	return EXIT_SUCCESS;
}

static int create_expanded_matrix(Context *context)
{
	size_t new_W = 2 * context->W;

	context->expanded_matrix = (double *)malloc(context->H * new_W * sizeof(double));
	if (!context->expanded_matrix)
	{
		free(context->matrix);
		return ERROR_OUT_OF_MEMORY;
	}

	for (size_t i = 0; i < context->H; i++)
	{
		size_t destination = i * new_W;
		size_t source = i * context->W;
		memcpy(&context->expanded_matrix[destination], &context->matrix[source], context->W * sizeof(double));

		for (size_t j = context->W; j < new_W; j++)
		{
			context->expanded_matrix[i * new_W + j] = (i == j - context->W);
		}
	}
	return EXIT_SUCCESS;
}

static void swap(double *matrix, size_t new_W, size_t row1, size_t row2)
{
	for (size_t col = 0; col < new_W; col++)
	{
		double temp = matrix[row1 * new_W + col];
		matrix[row1 * new_W + col] = matrix[row2 * new_W + col];
		matrix[row2 * new_W + col] = temp;
	}
}

static int gauss_method(Context *context, double EPSILON)
{
	size_t curr_row, max_row;
	size_t row = 0, col = 0;
	size_t new_W = 2 * context->W;
	while (row < context->H && col < context->W)
	{
		double max_value = 0.0;
		max_row = row;
		for (curr_row = row; curr_row < context->H; curr_row++)
		{
			if (fabs(context->expanded_matrix[curr_row * new_W + col]) > max_value)
			{
				max_value = fabs(context->expanded_matrix[curr_row * new_W + col]);
				max_row = curr_row;
			}
		}

		if (max_value < EPSILON)
		{
			return NO_SOLUTION;
		}

		if (max_row != row)
		{
			swap(context->expanded_matrix, new_W, row, max_row);
		}

		max_value = context->expanded_matrix[row * new_W + col];
		for (curr_row = col; curr_row < new_W; curr_row++)
		{
			context->expanded_matrix[row * new_W + curr_row] /= max_value;
		}

		for (size_t curr_row = 0; curr_row < context->H; curr_row++)
		{
			if (curr_row != row)
			{
				double factor = context->expanded_matrix[curr_row * new_W + col];
				for (size_t curr_col = col; curr_col < new_W; curr_col++)
				{
					context->expanded_matrix[curr_row * new_W + curr_col] -= factor * context->expanded_matrix[row * new_W + curr_col];
				}
			}
		}
		++row;
		++col;
	}

	return EXIT_SUCCESS;
}

static int write_matrix(Context *context)
{
	size_t new_W = 2 * context->W;

	if (context->same_file)
	{
		fclose(context->input_file);
		context->input_file = NULL;

		context->output_file = fopen(context->output_filename, "w");
		if (!context->output_file)
		{
			return ERROR_CANNOT_OPEN_FILE;
		}
	}

	if (fprintf(context->output_file, "%zu %zu\n", context->W, context->H) < 0)
	{
		return ERROR_WRITE_TO_FILE;
	}

	for (size_t i = 0; i < context->H; i++)
	{
		for (size_t j = context->W; j < new_W; j++)
		{
			if (fprintf(context->output_file, "%g ", context->expanded_matrix[i * new_W + j]) < 0)
			{
				return ERROR_WRITE_TO_FILE;
			}
		}
		if (fprintf(context->output_file, "\n") < 0)
		{
			return ERROR_WRITE_TO_FILE;
		}
	}

	return EXIT_SUCCESS;
}

static int no_solution(Context *context)
{
	if (context->same_file)
	{
		fclose(context->input_file);
		context->input_file = NULL;

		context->output_file = fopen(context->output_filename, "w");
		if (!context->output_file)
		{
			return ERROR_CANNOT_OPEN_FILE;
		}
	}

	if (fputs("no_solution\n", context->output_file) == EOF)
	{
		return ERROR_WRITE_TO_FILE;
	}

	return EXIT_SUCCESS;
}

int main(int argc, char *argv[])
{
	Context context;
	memset(&context, 0, sizeof(Context));
	int result;

	if (argc != 3)
	{
		fprintf(stderr, "Error: %s\n", error_message_table[ERROR_INCORRECT_NUMBER_OF_ARGUMENTS]);
		fputs("Usage: program_name <input_file> <output_file>\n", stderr);
		return EXIT_FAILURE;
	}

	context.same_file = strcmp(argv[1], argv[2]) == 0;
	context.output_filename = argv[2];

	context.input_file = fopen(argv[1], "r");
	if (!context.input_file)
	{
		return release_context(&context, ERROR_CANNOT_OPEN_FILE);
	}

	if (!context.same_file)
	{
		context.output_file = fopen(argv[2], "w");
		if (!context.output_file)
		{
			return release_context(&context, ERROR_CANNOT_OPEN_FILE);
		}
	}
	else
	{
		context.output_file = NULL;
	}

	if ((result = read_matrix(&context)))
	{
		return release_context(&context, result);
	}

	if (context.H != context.W)
	{
		if ((result = no_solution(&context)) != EXIT_SUCCESS)
		{
			return release_context(&context, result);
		}
		return release_context(&context, EXIT_SUCCESS);
	}

	if ((result = create_expanded_matrix(&context)) != EXIT_SUCCESS)
	{
		return release_context(&context, result);
	}

	if ((result = gauss_method(&context, EPSILON)) != EXIT_SUCCESS)
	{
		if (result == NO_SOLUTION)
		{
			if ((result = no_solution(&context)) != EXIT_SUCCESS)
			{
				return release_context(&context, result);
			}
			return release_context(&context, EXIT_SUCCESS);
		}
		else
		{
			return release_context(&context, result);
		}
	}

	if ((result = write_matrix(&context)) != EXIT_SUCCESS)
	{
		return release_context(&context, result);
	}
	return release_context(&context, EXIT_SUCCESS);
}
