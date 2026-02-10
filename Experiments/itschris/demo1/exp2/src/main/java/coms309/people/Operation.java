package coms309.people;

public class Operation {

    String identifier;

    char operation;

    int op1;

    int op2;

    public Operation(){}

    public Operation(String identifier, String operation, int operand1, int operand2){
        this.identifier = identifier;
        this.operation = operation.charAt(0);
        op1 = operand1;
        op2 = operand2;
    }

    public int performOperation(){
        int temp;
        switch(operation){
            case '+':
                return op1 + op2;
            case '-':
                return op1 - op2;
            case '*':
            case 'x':
                return op1 * op2;
            case '/':
                return op1 / op2;
            case '%':
                return op1 % op2;
            default:
                return Integer.MAX_VALUE;
        }
    }

    private boolean isValidOperation(){return operation == '+' || operation == '-' || operation == '*' || operation == 'x' || operation == '/';}


    @Override
    public String toString(){return isValidOperation() ? identifier + ": " + op1 + " " + operation + " " + op2 + " = " + performOperation() + "\n" : "ERROR: Invalid operation was added for operation " + identifier + "\n";}

    public int getOp1() {
        return op1;
    }

    public int getOp2() {
        return op2;
    }

    public char getOperation() {
        return operation;
    }

    public String getIdentifier() {
        return identifier;
    }
}
