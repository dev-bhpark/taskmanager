// Maven automatically make the source root as "../src/main/java/"
package com.personal.taskmanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.ResponseEntity;

/*
	Tells Spring to manage this class as a web controller
 	and write its handler methods' return values into HTTP response bodies
*/
@RestController
public class HelloController{

	/*
	 	Tells Spring to invoke the associated method whenever it receives an
		HTTP GET request matching "/hello".
	 */
	@GetMapping("/hello")
	public String hello(){
		return "Hello World!\n";
	}
	/*
	// GET being handled with a pattern of "/tasks/{id}"
	@GetMapping("/tasks/{id}")
	
	 	PathVariable extracts the variable from the URL and sent it to "int id"
	 
	public ResponseEntity<String> getTask(@PathVariable("id") int id){

		if(id <= 0){
			
			 	Method of Chaining
			 	ResponseEntity.badRequest()
					- Creates a response builder with status 400
				.body()
					- Sets the response body and builds the response
			 
			return ResponseEntity.badRequest().body("Invalid Task ID\n");

		}

		return ResponseEntity.ok("Task ID: " + id + "\n");
	}
	*/

}
