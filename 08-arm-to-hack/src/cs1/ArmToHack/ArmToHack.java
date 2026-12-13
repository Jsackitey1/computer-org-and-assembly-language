import java.util.Scanner;
import java.io.PrintWriter;
import java.util.HashMap;
import java.io.File;
import java.io.FileNotFoundException;

public class ArmToHack {
    private Scanner input;
    private int lineNumber;
    private PrintWriter output;
    private HashMap<String, Integer> registers;
    private HashMap<String, String> jumps;
    private HashMap<String, Integer> labels;
    private HashMap<Integer, String> pendingJumps;
    
    public ArmToHack(){
        lineNumber  = 0;
        registers = new HashMap<>();
        jumps = new HashMap<>();
        labels = new HashMap<>();
        pendingJumps = new HashMap<>();
        
        for(int i = 0; i < 16; i++){
            registers.put("R" + i, i);
        }
        
        registers.put("FP", 12);
        registers.put("SP", 13);
        registers.put("LR", 14);
        registers.put("PC", 15);
        
        jumps.put("B", "JMP");
        jumps.put("BAL", "JMP");
        jumps.put("BEQ", "JEQ");
        jumps.put("BNE", "JNE");
        jumps.put("BLT", "JLT");
        jumps.put("BLE", "JLE");
        jumps.put("BGE", "JGE");
        jumps.put("BGT", "JGT");
        jumps.put("BMI", "JLT");
        jumps.put("BPL", "JGE");
        jumps.put("BL", "JMP");
    }
    
    public void reset(){
        lineNumber = 0;
        labels.clear();
        pendingJumps.clear();
    }
    
    private void write_line(String line){
        output.println(line);
        lineNumber++;
    }
    
    public void translateFirstPass(String inFilename, String outFilename) throws FileNotFoundException{
        try(Scanner source  = new Scanner(new File(inFilename));
            PrintWriter destination = new PrintWriter(outFilename)){
            input = source;
            output = destination;
            
            while(input.hasNextLine()){
                Line line = new Line(input.nextLine());
                String first = line.peekFirst();
                
                if(first.isEmpty()){
                    continue;
                }
                
                if(line.peekSecond().isEmpty() && !first.equals("END")){
                    if(labels.containsKey(first)){
                        throw new IllegalArgumentException("Duplicate label: " + first);
                    }
                    
                    labels.put(first, lineNumber);
                    continue;
                }
                
                translate(line);
            }
        }
    }
    
    public void translate(String inFilename, String outFilename) throws FileNotFoundException{
        reset();
        
        String tmpFilename = inFilename + ".tmp";
        try {
            translateFirstPass(inFilename, tmpFilename);
            translateSecondPass(tmpFilename, outFilename);
        } finally {
            new File(tmpFilename).delete();
        }
    }
    
    public void translate(Line line){
        String instruction = line.extractToken();
        
        switch(instruction){
            case "MOV":
                translateMOV(line);
                break;
            case "ADD":
                translateADD(line);
                break;
            case "SUB":
                translateSUB(line);
                break;
            case "CMP":
                translateCMP(line);
                break;
            case "END":
                translateEND(line);
                break;   
            default:
                if(jumps.containsKey(instruction)){
                    translateJumps(instruction, line);
                    break;
                }
                throw new IllegalArgumentException("Unknown instruction: " + instruction);
        }
    }
    
    private int getRegister(String token){
        Integer reg = registers.get(token);
        if(reg == null){
            throw new IllegalArgumentException("Unknown register: " + token);
        }
        return reg;
    }
    
    public void translateMOV(Line line){
        int dest = getRegister(line.extractToken());
        write_oper2(line.extractToken());
        
        write_line("@" + dest);
        write_line("M=D");
        write_pcjump(dest);
    }
    
    public void translateADD(Line line){
        int dest = getRegister(line.extractToken());
        int left = getRegister(line.extractToken());
        write_oper2(line.extractToken());
        
        write_line("@" + left);
        write_line("D=D+M");
        write_line("@" + dest);
        write_line("M=D");
        write_pcjump(dest);
    }
    
    public void translateSUB(Line line){
        int dest = getRegister(line.extractToken());
        int left = getRegister(line.extractToken());
        write_oper2(line.extractToken());
        
        write_line("@" + left);
        write_line("D=M-D");
        write_line("@" + dest);
        write_line("M=D");
        write_pcjump(dest);
    }
    
    public void translateCMP(Line line){
        int left = getRegister(line.extractToken());
        write_oper2(line.extractToken());
        
        write_line("@" + left);
        write_line("D=M-D");
    }
    
    public void translateEND(Line line){
        write_line("@" + lineNumber);
        write_line("0;JMP");
    }
    
    public void translateJumps(String instruction, Line line){
        String label = line.extractToken();
        Integer address = labels.get(label);
        if(instruction.equals("BL")){
            int returnAddress = lineNumber + 6;
            
            write_line("@" + returnAddress);
            write_line("D=A");
            write_line("@" + registers.get("LR"));
            write_line("M=D");             
        }
        
        if(address != null){
            write_line("@" + address);
        }
        
        else{
            pendingJumps.put(lineNumber, label);
            write_line("@-1");
        }
        
        String jumpCode = jumps.get(instruction);
        if(jumpCode.equals("JMP")){
            write_line("0;JMP");
        } else {
            write_line("D;" + jumpCode);
        }
    }
    
    public void translateSecondPass(String inFilename, String outFilename) throws FileNotFoundException{
        lineNumber  = 0;
        try (Scanner src = new Scanner(new File(inFilename));
             PrintWriter dest = new PrintWriter(outFilename)){
            input = src;
            output = dest;
                 
            while(input.hasNextLine()){
                String hackLine = input.nextLine();
                String label = pendingJumps.get(lineNumber);
                 
                if(label != null){
                    Integer addre = labels.get(label);
                     
                    if(addre == null){
                        throw new IllegalArgumentException("Unknown label: " + label);
                    }
                     
                    hackLine = "@" + addre;
                }
                write_line(hackLine);
            }
        }
    }
    
    private void write_oper2(String token){
        if(token.isEmpty()){
            throw new IllegalArgumentException("Missing operand2");
        }
        
        if(token.charAt(0) == '#'){
            int value = Integer.parseInt(token.substring(1));
            if(value < -32768 || value > 32767){
                throw new IllegalArgumentException("Constant outside 16-bit signed range: " + token);
            }
        
            if(value == -32768){
                write_line("@32767");
                write_line("D=!A");
            }
        
            else if(value < 0){
                write_line("@" +(-value));
                write_line("D=-A");
            }
        
            else{
                write_line("@" + value);
                write_line("D=A");
            }
        }
        
        else{
            int address = getRegister(token);
            write_line("@" + address);
            write_line("D=M");
        }
    }
    
    private void write_pcjump(int dest){
        if(dest == registers.get("PC")){
            write_line("A=M");
            write_line("0;JMP");
        }
    }
    
    public static void main(String[] args) throws FileNotFoundException{
        ArmToHack translator = new ArmToHack();
        if(args.length == 2){
            translator.translate(args[0], args[1]);
        } else if(args.length == 1){
            String inFile = args[0];
            String outFile = inFile.endsWith(".arm")
                ? inFile.substring(0, inFile.length() - 4) + ".asm"
                : inFile + ".asm";
            translator.translate(inFile, outFile);
        } else {
            translator.translate("res/program3.arm", "res/program3.asm");
        }
    }
}