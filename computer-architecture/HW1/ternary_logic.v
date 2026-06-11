module not_gate(in, out);
  input wire in;
  output wire out;

  supply1 vdd;
  supply0 gnd;

  pmos pmos1(out, vdd, in);
  nmos nmos1(out, gnd, in);
endmodule

module nand_gate(in1, in2, out);
  input wire in1;
  input wire in2;
  output wire out;

  supply0 gnd;
  supply1 pwr;

  wire nmos1_out;

  pmos pmos1(out, pwr, in1);
  pmos pmos2(out, pwr, in2);
  nmos nmos1(nmos1_out, gnd, in1);
  nmos nmos2(out, nmos1_out, in2);
endmodule

module nor_gate(in1, in2, out);
  input wire in1;
  input wire in2;
  output wire out;

  supply0 gnd;
  supply1 pwr;

  wire pmos1_out;

  pmos pmos1(pmos1_out, pwr, in1);
  pmos pmos2(out, pmos1_out, in2);
  nmos nmos1(out, gnd, in1);
  nmos nmos2(out, gnd, in2);
endmodule

module and_gate(in1, in2, out);
  input wire in1;
  input wire in2;
  output wire out;

  wire nand_out;

  nand_gate nand_gate1(in1, in2, nand_out);
  not_gate not_gate1(nand_out, out);
endmodule

module or_gate(in1, in2, out);
  input wire in1;
  input wire in2;
  output wire out;

  wire nor_out;

  nor_gate nor_gate1(in1, in2, nor_out);
  not_gate not_gate1(nor_out, out);
endmodule

module xor_gate(in1, in2, out);
  input wire in1;
  input wire in2;
  output wire out;

  wire not_in1;
  wire not_in2;

  wire and_out1;
  wire and_out2;

  wire or_out1;

  not_gate not_gate1(in1, not_in1);
  not_gate not_gate2(in2, not_in2);

  and_gate and_gate1(in1, not_in2, and_out1);
  and_gate and_gate2(not_in1, in2, and_out2);

  or_gate or_gate1(and_out1, and_out2, out);
endmodule

module ternary_min(a, b, out);
  input [1:0] a;
  input [1:0] b;
  output [1:0] out;

  wire not_a1;
  wire not_b1;
  wire xor_a1a0;
  wire xor_b1b0;
  wire or_ab;
  wire and_result;

  and_gate and_out_1(a[1], b[1], out[1]);

  not_gate nota_1(a[1], not_a1);
  not_gate nota_2(b[1], not_b1);
  or_gate or_ab_gate(not_a1, not_b1, or_ab);
  xor_gate xor_a1a0_gate(a[1], a[0], xor_a1a0);
  xor_gate xor_b1b0_gate(b[1], b[0], xor_b1b0);
  and_gate and_out_0(or_ab, xor_a1a0, and_result);
  and_gate and_out_final(and_result, xor_b1b0, out[0]);
endmodule

module ternary_max(a, b, out);
  input [1:0] a;
  input [1:0] b;
  output [1:0] out;

  wire or_result_1;
  wire or_result_2;

  or_gate or_out_1(a[1], b[1], out[1]);
  or_gate or_out_2(a[0], b[0], or_result_1);
  and_gate and_out_1(out[1], or_result_1, or_result_2);
  xor_gate xor_final(or_result_2, or_result_1, out[0]);
endmodule

module ternary_any(a, b, out);
  input [1:0] a;
  input [1:0] b;
  output [1:0] out;

  wire or_a;
  wire or_b;
  wire or_combined;
  wire out_combined;

  wire or_ab1;
  wire and_ab0;

  wire and_a0b0;
  wire a0;
  wire a1;
  wire b0;
  wire b1;
  wire a11;
  wire b1a1;
  wire b11;
  wire a1b1;
  wire out_final;

  or_gate or_a_gate(a[0], a[1], or_a);
  or_gate or_b_gate(b[0], b[1], or_b);

  and_gate and_combined(or_a, or_b, or_combined);

  or_gate or_ab1_gate(a[1], b[1], or_ab1);

  and_gate and_out_1(or_combined, or_ab1, out[1]);

  and_gate and_ab0_gate(a[0], b[0], and_ab0);

  not_gate not_a0(a[0], a0);
  not_gate not_a1(a[1], a1);
  not_gate not_b0(b[0], b0);
  not_gate not_b1(b[1], b1);

  and_gate and_a11(a0, a1, a11);
  and_gate and_b1a1(b[1], a11, b1a1);

  and_gate and_b11(b0, b1, b11);
  and_gate and_a1b1(a[1], b11, a1b1);

  or_gate or_out_final(b1a1, a1b1, out_final);
  or_gate out_0(out_final, and_ab0, out[0]);
endmodule

module ternary_consensus(a, b, out);
  input [1:0] a;
  input [1:0] b;
  output [1:0] out;

  wire out_1;
  wire xor_ab1;
  wire xor_ab2;

  and_gate and_out_1(a[1], b[1], out[1]);

  xor_gate xor_ab1_gate(a[1], b[1], xor_ab1);
  xor_gate xor_ab2_gate(a[0], b[0], xor_ab2);

  or_gate or_out_01(xor_ab1, xor_ab2, out_1);
  or_gate out_final(a[0], out_1, out[0]);
endmodule
