package coms309.people;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;


import java.util.HashMap;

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
    @GetMapping("/people/find/firstName/{firstName}")
    public Person getPerson(@PathVariable String firstName) {
        Person p = peopleList.get(firstName);
        return p;
    }
    @GetMapping("/people/find/lastName/{lastName}")
    public Person getPersonLast(@PathVariable String lastName) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getLastName().equals(lastName)) {
                return entry.getValue();
            }
        }
        return null; // or handle the case where the person is not found
    }
    @GetMapping("/people/find/address/{address}")
    public Person getPersonByAddress(@PathVariable String address) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getAddress().equals(address)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @GetMapping("/people/find/telephone/{telephone}")
    public Person getPersonByTelephone(@PathVariable String telephone) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getTelephone().equals(telephone)) {
                return entry.getValue();
            }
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
    @PutMapping("/people/put/firstName/{firstName}")
    public Person updatePerson(@PathVariable String firstName, @RequestBody Person p) {
        Person existingPerson = peopleList.remove(firstName);
        if (existingPerson != null) {
            p.setLastName(existingPerson.getLastName());
            p.setAddress(existingPerson.getAddress());
            p.setTelephone(existingPerson.getTelephone());
        }
        peopleList.put(p.getFirstName(), p);
        return peopleList.get(p.getFirstName());
    }
    // THIS IS THE UPDATE OPERATION FOR LAST NAME
    @PutMapping("/people/put/lastName/{lastName}")
    public Person updatePersonLastName(@PathVariable String lastName, @RequestBody Person p) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getLastName().equals(lastName)) {
                Person existingPerson = entry.getValue();
                p.setFirstName(existingPerson.getFirstName());
                p.setAddress(existingPerson.getAddress());
                p.setTelephone(existingPerson.getTelephone());
                peopleList.put(existingPerson.getFirstName(), p);
                return p;
            }
        }
        return null; // or handle the case where the person is not found
    }

    @PutMapping("/people/put/address/{address}")
    public Person updatePersonAddress(@PathVariable String address, @RequestBody Map<String, String> updates) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getAddress().equals(address)) {
                Person existingPerson = entry.getValue();
                if (updates.containsKey("address")) {
                    existingPerson.setAddress(updates.get("address"));
                }
                return existingPerson;
            }
        }
        return null; // or handle the case where the person is not found
    }

    @PutMapping("/people/put/telephone/{telephone}")
    public Person updatePersonTelephone(@PathVariable String telephone, @RequestBody Person p) {
        for (Map.Entry<String, Person> entry : peopleList.entrySet()) {
            if (entry.getValue().getTelephone().equals(telephone)) {
                Person existingPerson = entry.getValue();
                p.setFirstName(existingPerson.getFirstName());
                p.setLastName(existingPerson.getLastName());
                p.setAddress(existingPerson.getAddress());
                peopleList.put(existingPerson.getFirstName(), p);
                return p;
            }
        }
        return null; // or handle the case where the person is not found
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // in this case because of @ResponseBody
    // Note: To DELETE we use delete method
    // THIS IS THE DELETE OPERATION FOR FIRST NAME
    @DeleteMapping("/people/delete/firstName/{firstName}")
    public HashMap<String, Person> deletePersonByFirstName(@PathVariable String firstName) {
        peopleList.remove(firstName);
        return peopleList;
    }

    // THIS IS THE DELETE OPERATION FOR LAST NAME
    @DeleteMapping("/people/delete/lastName/{lastName}")
    public HashMap<String, Person> deletePersonByLastName(@PathVariable String lastName) {
        peopleList.entrySet().removeIf(entry -> entry.getValue().getLastName().equals(lastName));
        return peopleList;
    }

    // THIS IS THE DELETE OPERATION FOR ADDRESS
    @DeleteMapping("/people/delete/address/{address}")
    public HashMap<String, Person> deletePersonByAddress(@PathVariable String address) {
        peopleList.entrySet().removeIf(entry -> entry.getValue().getAddress().equals(address));
        return peopleList;
    }

    // THIS IS THE DELETE OPERATION FOR TELEPHONE
    @DeleteMapping("/people/delete/telephone/{telephone}")
    public HashMap<String, Person> deletePersonByTelephone(@PathVariable String telephone) {
        peopleList.entrySet().removeIf(entry -> entry.getValue().getTelephone().equals(telephone));
        return peopleList;
    }
}

