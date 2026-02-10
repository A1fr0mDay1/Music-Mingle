package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
class WelcomeController {
    @GetMapping("/hello")
    public String hello() {
        return "Hello! This is the updated hello page for COMS 309. Test 1";
    }

    @GetMapping("/greet")
    public String greet(@RequestParam String name) {
        return "Greetings, " + name + "!";
    }

    @GetMapping("/hello/{name}")
    public String welcome(@PathVariable String name) {
        return "Greetings, " + name + "! Welcome to the new and improved COMS 309!";
    }
    @GetMapping("/goodbye")
    public String goodbye() {
        return "Goodbye! See you next time!";
    }

    @GetMapping("/goodbye/{name}")
    public String farewell(@PathVariable String name) {
        return "Farewell, " + name + "! Until we meet again!";
        }
    }