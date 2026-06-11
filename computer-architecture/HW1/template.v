module mux_8_1(a, d, out);
  input [2:0] a;
  input [0:7] d;
  output out;
  reg out;
  always @ (a or d) begin
    case (a)
      3'b000: out <= d[0];
      3'b001: out <= d[1];
      3'b010: out <= d[2];
      3'b011: out <= d[3];
      3'b100: out <= d[4];
      3'b101: out <= d[5];
      3'b110: out <= d[6];
      3'b111: out <= d[7];
    endcase
  end
endmodule
 
module mux_func(a, b, c, out);
    input a, b, c;
    output out;
    wire nand_b_c;
    wire or_result;
    
    assign nand_b_c = ~(b & c);
    
    assign or_result = a | nand_b_c;
    
    assign out = ~or_result;
    
endmodule