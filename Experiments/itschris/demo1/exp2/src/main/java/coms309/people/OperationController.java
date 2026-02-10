package coms309.people;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
public class OperationController {
    HashMap<String, Operation> opList = new HashMap<>();

    @GetMapping("/ops")
    public HashMap<String, Operation> getOps(){return opList;}

    @PostMapping("/ops")
    public String createOp(@RequestBody Operation operation){
        opList.put(operation.getIdentifier(), operation);
        return "Operation " + operation.getIdentifier() + " added";
    }

    @GetMapping("/ops/{id}")
    public String returnOp(@PathVariable String id){return opList.get(id).toString();}

    @PutMapping("/ops/{id}")
    public Operation updateOp(@RequestBody Operation operation, @PathVariable String id){
        opList.remove(id);
        opList.put(operation.getIdentifier(), operation);
        return operation;
    }

    @DeleteMapping("/ops/{id}")
    public HashMap<String, Operation> deleteOp(@PathVariable String id){
        opList.remove(id);
        return opList;
    }
}
