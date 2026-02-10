package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import static java.lang.Integer.parseInt;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }


    @GetMapping("/square/{num}")
    public String squaring(@PathVariable String num) {
        int number = parseInt(num);
        return num + " squared = " + (number * number);
    }

    @GetMapping("/square")
    public String squaring(@RequestParam int num){
        return num + " squared = " + (num * num);
    }

    @GetMapping("/mult/{num1}/{num2}")
    public String multing(@PathVariable int num1, @PathVariable int num2){
        return num1 + " * " + num2 + " = " + (num1 * num2);
    }


}