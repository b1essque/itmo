module alu(a, b, control, res);
  input [3:0] a, b; // Операнды
  input [2:0] control; // Управляющие сигналы для выбора операции

  output [3:0] res; // Результат

  wire [3:0] and_res, and_not_res, or_res, or_not_res, add_res, sub_res;
  wire [3:0] slt_signed;

  assign and_res = a & b;
  assign and_not_res = a & ~b;
  assign or_res = a | b;
  assign or_not_res = a | ~b;
  assign add_res = a + b;
  assign sub_res = a - b;

  assign slt_signed = ($signed(a) < $signed(b));
  assign slt_result = slt_signed ? 4'b0001 : 4'b0000;

  assign res = (control == 3'b000) ? and_res :
               (control == 3'b001) ? and_not_res :
               (control == 3'b010) ? or_res :
               (control == 3'b011) ? or_not_res :
               (control == 3'b100) ? sub_res :
               (control == 3'b101) ? add_res :
               (control == 3'b110) ? slt_result : 
               4'b0000; 
endmodule

module d_latch(clk, d, we, q);
  input clk; // Сигнал синхронизации
  input d; // Бит для записи в ячейку
  input we; // Необходимо ли перезаписать содержимое ячейки

  output reg q; // Сама ячейка
  // Изначально в ячейке хранится 0
  initial begin
    q <= 0;
  end
  // Значение изменяется на переданное на спаде сигнала синхронизации
  always @ (negedge clk) begin
    // Запись происходит при we = 1
    if (we) begin
      q <= d;
    end
  end
endmodule

module register_file(clk, rd_addr, we_addr, we_data, rd_data, we);
  input clk; // Сигнал синхронизации
  input [1:0] rd_addr, we_addr; // Номера регистров для чтения и записи
  input [3:0] we_data; // Данные для записи в регистровый файл
  input we; // Необходимо ли перезаписать содержимое регистра
        
  output [3:0] rd_data; // Данные, полученные в результате чтения из регистрового файла

  wire [3:0] reg_out [3:0];  
  wire [3:0] we_signals; 

  assign we_signals[0] = we & (we_addr == 2'b00);
  assign we_signals[1] = we & (we_addr == 2'b01);
  assign we_signals[2] = we & (we_addr == 2'b10);
  assign we_signals[3] = we & (we_addr == 2'b11);

  d_latch reg0_bit0(.clk(clk), .d(we_data[0]), .we(we_signals[0]), .q(reg_out[0][0]));
  d_latch reg0_bit1(.clk(clk), .d(we_data[1]), .we(we_signals[0]), .q(reg_out[0][1]));
  d_latch reg0_bit2(.clk(clk), .d(we_data[2]), .we(we_signals[0]), .q(reg_out[0][2]));
  d_latch reg0_bit3(.clk(clk), .d(we_data[3]), .we(we_signals[0]), .q(reg_out[0][3]));

  d_latch reg1_bit0(.clk(clk), .d(we_data[0]), .we(we_signals[1]), .q(reg_out[1][0]));
  d_latch reg1_bit1(.clk(clk), .d(we_data[1]), .we(we_signals[1]), .q(reg_out[1][1]));
  d_latch reg1_bit2(.clk(clk), .d(we_data[2]), .we(we_signals[1]), .q(reg_out[1][2]));
  d_latch reg1_bit3(.clk(clk), .d(we_data[3]), .we(we_signals[1]), .q(reg_out[1][3]));

  d_latch reg2_bit0(.clk(clk), .d(we_data[0]), .we(we_signals[2]), .q(reg_out[2][0]));
  d_latch reg2_bit1(.clk(clk), .d(we_data[1]), .we(we_signals[2]), .q(reg_out[2][1]));
  d_latch reg2_bit2(.clk(clk), .d(we_data[2]), .we(we_signals[2]), .q(reg_out[2][2]));
  d_latch reg2_bit3(.clk(clk), .d(we_data[3]), .we(we_signals[2]), .q(reg_out[2][3]));

  d_latch reg3_bit0(.clk(clk), .d(we_data[0]), .we(we_signals[3]), .q(reg_out[3][0]));
  d_latch reg3_bit1(.clk(clk), .d(we_data[1]), .we(we_signals[3]), .q(reg_out[3][1]));
  d_latch reg3_bit2(.clk(clk), .d(we_data[2]), .we(we_signals[3]), .q(reg_out[3][2]));
  d_latch reg3_bit3(.clk(clk), .d(we_data[3]), .we(we_signals[3]), .q(reg_out[3][3]));

  assign rd_data = (rd_addr == 2'b00) ? reg_out[0] :
                   (rd_addr == 2'b01) ? reg_out[1] :
                   (rd_addr == 2'b10) ? reg_out[2] :
                   reg_out[3];
endmodule


module counter(clk, addr, control, immediate, data);
  input clk; // Сигнал синхронизации
  input [1:0] addr; // Номер значения счетчика которое читается или изменяется
  input [3:0] immediate; // Целочисленная константа, на которую увеличивается/уменьшается значение счетчика
  input control; // 0 - операция инкремента, 1 - операция декремента

  output [3:0] data; // Данные из значения под номером addr, подающиеся на выход

  wire [3:0] counters [3:0]; 
  wire [3:0] new_value; 
  wire [3:0] selected_counter; 
  wire [3:0] we_signals;  

  assign we_signals[0] = (addr == 2'b00);
  assign we_signals[1] = (addr == 2'b01);
  assign we_signals[2] = (addr == 2'b10);
  assign we_signals[3] = (addr == 2'b11);

  assign selected_counter = (addr == 2'b00) ? counters[0] :
                            (addr == 2'b01) ? counters[1] :
                            (addr == 2'b10) ? counters[2] :
                            counters[3];

  assign new_value = selected_counter + (control ? -immediate : immediate);

  d_latch counter0_bit0(.clk(clk), .d(new_value[0]), .we(we_signals[0]), .q(counters[0][0]));
  d_latch counter0_bit1(.clk(clk), .d(new_value[1]), .we(we_signals[0]), .q(counters[0][1]));
  d_latch counter0_bit2(.clk(clk), .d(new_value[2]), .we(we_signals[0]), .q(counters[0][2]));
  d_latch counter0_bit3(.clk(clk), .d(new_value[3]), .we(we_signals[0]), .q(counters[0][3]));

  d_latch counter1_bit0(.clk(clk), .d(new_value[0]), .we(we_signals[1]), .q(counters[1][0]));
  d_latch counter1_bit1(.clk(clk), .d(new_value[1]), .we(we_signals[1]), .q(counters[1][1]));
  d_latch counter1_bit2(.clk(clk), .d(new_value[2]), .we(we_signals[1]), .q(counters[1][2]));
  d_latch counter1_bit3(.clk(clk), .d(new_value[3]), .we(we_signals[1]), .q(counters[1][3]));

  d_latch counter2_bit0(.clk(clk), .d(new_value[0]), .we(we_signals[2]), .q(counters[2][0]));
  d_latch counter2_bit1(.clk(clk), .d(new_value[1]), .we(we_signals[2]), .q(counters[2][1]));
  d_latch counter2_bit2(.clk(clk), .d(new_value[2]), .we(we_signals[2]), .q(counters[2][2]));
  d_latch counter2_bit3(.clk(clk), .d(new_value[3]), .we(we_signals[2]), .q(counters[2][3]));

  d_latch counter3_bit0(.clk(clk), .d(new_value[0]), .we(we_signals[3]), .q(counters[3][0]));
  d_latch counter3_bit1(.clk(clk), .d(new_value[1]), .we(we_signals[3]), .q(counters[3][1]));
  d_latch counter3_bit2(.clk(clk), .d(new_value[2]), .we(we_signals[3]), .q(counters[3][2]));
  d_latch counter3_bit3(.clk(clk), .d(new_value[3]), .we(we_signals[3]), .q(counters[3][3]));

  assign data = selected_counter;
endmodule
