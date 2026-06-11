`include "util.v"

module mips_cpu(clk, pc, pc_new, instruction_memory_a, instruction_memory_rd, data_memory_a, data_memory_rd, data_memory_we, data_memory_wd,
                register_a1, register_a2, register_a3, register_we3, register_wd3, register_rd1, register_rd2);
  // сигнал синхронизации
  input clk;
  // текущее значение регистра PC
  inout [31:0] pc;
   // новое значение регистра PC (адрес следующей команды)
  output reg [31:0] pc_new;
  // we для памяти данных
  output reg data_memory_we;
  // адреса памяти и данные для записи памяти данных
  output reg [31:0] instruction_memory_a, data_memory_a, data_memory_wd;
  // данные, полученные в результате чтения из памяти
  inout [31:0] instruction_memory_rd, data_memory_rd;
  // we3 для регистрового файла
  output reg register_we3;
  // номера регистров
  output reg [4:0] register_a1, register_a2, register_a3;
  // данные для записи в регистровый файл
  output reg [31:0] register_wd3;
  // данные, полученные в результате чтения из регистрового файла
  inout [31:0] register_rd1, register_rd2;


  wire [5:0] opcode = instruction_memory_rd[31:26];
  wire [4:0] rt = instruction_memory_rd[20:16];
  wire [4:0] rd = instruction_memory_rd[15:11];
  wire [4:0] rs = instruction_memory_rd[25:21];
  wire [15:0] imm = instruction_memory_rd[15:0];
  wire [5:0] funct = instruction_memory_rd[5:0];
  wire [25:0] addr = instruction_memory_rd[25:0];
 
  wire [31:0] sign_ext_imm;
  wire [31:0] branch_target;
  wire [31:0] pc_incremented;
  wire [31:0] branch_address_value;
  wire [31:0] jump_addr = {pc_incremented[31:28], addr, 2'b00};

  sign_extend sign_ext(.in(imm), .out(sign_ext_imm));
  shl_2 shl2(.in(sign_ext_imm), .out(branch_target));
  adder pc_incr(.a(pc), .b(32'd4), .out(pc_incremented));
  adder branch_addr(.a(pc_incremented), 
  .b(branch_target), 
  .out(branch_address_value));

  always @(*) begin
    pc_new = pc_incremented;
    data_memory_we = 0;
    data_memory_a = 0;
    data_memory_wd = 0;
    register_we3 = 0;
    register_wd3 = 0;
    instruction_memory_a = pc;
    register_a1 = rs;
    register_a2 = rt;
    register_a3 = rd;
  
    case (opcode)
        6'b000000: begin 
        case (funct)
          6'b100000: begin 
            register_we3 = 1;
            register_wd3 = register_rd1 + register_rd2;
          end
          6'b100010: begin 
            register_we3 = 1;
            register_wd3 = register_rd1 - register_rd2;
          end
          6'b101010: begin 
            register_we3 = 1;
            register_wd3 = (register_rd1 < register_rd2) ? 32'd1 : 32'd0;
          end
          6'b100100: begin 
            register_we3 = 1;
            register_wd3 = register_rd1 & register_rd2;
          end
          6'b100101: begin 
            register_we3 = 1;
            register_wd3 = register_rd1 | register_rd2;
          end
          6'b001000: begin 
            pc_new = register_rd1;
          end
        endcase
      end
      6'b100011: begin 
        data_memory_a = register_rd1 + sign_ext_imm;
        register_a3 = rt;
        register_we3 = 1;
        register_wd3 = data_memory_rd;
      end
      6'b101011: begin 
        data_memory_a = register_rd1 + sign_ext_imm;
        data_memory_wd = register_rd2;
        data_memory_we = 1;
      end
      6'b000100: begin 
        if (register_rd1 == register_rd2) 
          pc_new = branch_address_value;
      end
      6'b000101: begin 
        if (register_rd1 != register_rd2) 
          pc_new = branch_address_value;
      end
      6'b000010: begin 
        pc_new = jump_addr;
      end
      6'b001000: begin 
        register_a3 = rt;
        register_we3 = 1;
        register_wd3 = register_rd1 + sign_ext_imm;
      end
      6'b000011: begin 
        register_a3 = 5'd31;
        register_wd3 = pc_incremented;
        register_we3 = 1;
        pc_new = jump_addr;
      end
    endcase
  end
endmodule