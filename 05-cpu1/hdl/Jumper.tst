load Jumper.hdl,
output-file Jumper.out,
compare-to Jumper.cmp,
output-list opcode%B2.3.2 zr%B1.1.1 ng%B1.1.1 jump%B2.1.2;
set opcode %B000,
set zr 0,
set ng 0,
eval,
output;

set opcode %B000,
set zr 0,
set ng 1,
eval,
output;

set opcode %B000,
set zr 1,
set ng 0,
eval,
output;

set opcode %B001,
set zr 0,
set ng 0,
eval,
output;

set opcode %B001,
set zr 0,
set ng 1,
eval,
output;

set opcode %B001,
set zr 1,
set ng 0,
eval,
output;

set opcode %B010,
set zr 0,
set ng 0,
eval,
output;

set opcode %B010,
set zr 0,
set ng 1,
eval,
output;

set opcode %B010,
set zr 1,
set ng 0,
eval,
output;

set opcode %B011,
set zr 0,
set ng 0,
eval,
output;

set opcode %B011,
set zr 0,
set ng 1,
eval,
output;

set opcode %B011,
set zr 1,
set ng 0,
eval,
output;

set opcode %B100,
set zr 0,
set ng 0,
eval,
output;

set opcode %B100,
set zr 0,
set ng 1,
eval,
output;

set opcode %B100,
set zr 1,
set ng 0,
eval,
output;

set opcode %B101,
set zr 0,
set ng 0,
eval,
output;

set opcode %B101,
set zr 0,
set ng 1,
eval,
output;

set opcode %B101,
set zr 1,
set ng 0,
eval,
output;

set opcode %B110,
set zr 0,
set ng 0,
eval,
output;

set opcode %B110,
set zr 0,
set ng 1,
eval,
output;

set opcode %B110,
set zr 1,
set ng 0,
eval,
output;

set opcode %B111,
set zr 0,
set ng 0,
eval,
output;

set opcode %B111,
set zr 0,
set ng 1,
eval,
output;

set opcode %B111,
set zr 1,
set ng 0,
eval,
output;

