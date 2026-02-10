package coms309.people;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.HashMap;
import java.util.Map;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class PeopleController {

    // Note that there is only ONE instance of PeopleController in 
    // Springboot system.
    HashMap<String, Person> peopleList = new  HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the people in the list and returns it in JSON format
    // This controller takes no input. 
    // Springboot automatically converts the list to JSON format 
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/people")
    public  HashMap<String,Person> getAllPersons() {
        return peopleList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // in this case because of @ResponseBody
    // Note: To CREATE we use POST method
    @PostMapping("/people")
    public  String createPerson(@RequestBody Person person) {
        System.out.println(person);
        peopleList.put(person.getFirstName(), person);
        return "New person "+ person.getFirstName() + " Saved";
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // in this case because of @ResponseBody
    // Note: To READ we use GET method
    @GetMapping("/people/find")
    public Person getPerson(@RequestParam(required = false) String firstName,
                            @RequestParam(required = false) String lastName,
                            @RequestParam(required = false) String address,
                            @RequestParam(required = false) String telephone) {
        if (firstName != null) {
            return peopleList.get(firstName);
        }
        else if (lastName != null) {
            return peopleList.values().stream()
                    .filter(person -> person.getLastName().equalsIgnoreCase(lastName))
                    .findFirst()
                    .orElse(null);
        }
        else if (address != null) {
            return peopleList.values().stream()
                    .filter(person -> person.getAddress().equalsIgnoreCase(address))
                    .findFirst()
                    .orElse(null);
        }
        else if (telephone != null) {
            return peopleList.values().stream()
                    .filter(person -> person.getTelephone().equalsIgnoreCase(telephone))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // in this case because of @ResponseBody
    // Note: To UPDATE we use PUT method
    @PutMapping("/people/update")
    public Person updatePerson(@RequestParam String identifier, @RequestBody Person p) {
        Person existingPerson = peopleList.get(identifier);
        if (existingPerson != null) {
            existingPerson.setFirstName(p.getFirstName());
            existingPerson.setLastName(p.getLastName());
            existingPerson.setAddress(p.getAddress());
            existingPerson.setTelephone(p.getTelephone());
            peopleList.put(identifier, existingPerson);
            return existingPerson;
        }
        return null;
    }

    // THIS IS THE DELETE OPERATION
    @DeleteMapping("/people/delete")
    public HashMap<String, Person> deletePerson(@RequestParam String identifier) {
        peopleList.entrySet().removeIf(entry -> entry.getKey().equals(identifier) ||
                entry.getValue().getLastName().equals(identifier) ||
                entry.getValue().getAddress().equals(identifier) ||
                entry.getValue().getTelephone().equals(identifier));
        return peopleList;
    }
}

