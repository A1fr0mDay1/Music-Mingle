package com.coms3090.musicmingle;

import com.coms3090.musicmingle.albums.AlbumInfo;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ChrisSystemTest {

    @LocalServerPort
    int port;

    @Before
    public void setUp() {
        RestAssured.port = 8080;
        RestAssured.baseURI = "http://coms-3090-021.class.las.iastate.edu";
    }


    @Test
    public void testOne(){
        Response response = RestAssured.given().body("" +
                "{" +
                "\"rating\" : 5.0,\n" +
                "\"review\" : \"Waow\",\n" +
                "\"username\" : \"useruseruser\",\n" +
                "\"albumArtist\" : \"Pink Floyd\",\n" +
                "\"albumTitle\" : \"The Dark Side of the Moon\",\n" +
                "\"albumYear\" : 1973\n" +
                "}").when().post("/post");
        int statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        String returnString = response.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("success", retObj.get("status"));
            assertEquals("Pink Floyd", ((AlbumInfo)retObj.get("album")).getArtist());
        }catch(JSONException e){
            e.printStackTrace();
        }
    }

    @Test
    public void testTwo(){
        Response response = RestAssured.given().body("" +
                "{" +
                "\"username\" : \"testuser1234,\n" +
                "\"email\" : \"yungtesta@test.com\",\n" +
                "\"password\" : \"pass\",\n" +
                "}").when().post("/users");
        int statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        String returnString = response.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("testuser1234", retObj.get("username"));
        }catch(JSONException e){
            e.printStackTrace();
        }
        Response otherResponse = RestAssured.given().body("" +
                "{" +
               "\"username\" : \"testuser1234,\n" +
                "}").when().delete("/users");
        assertEquals(200, statusCode);
        String returnStringTwo = response.getBody().asString();
        assertEquals("User testuser1234 deleted", returnStringTwo);
        Response otherOtherResponse = RestAssured.given().body("" +
                "{" +
                "\"username\" : \"testuser1234,\n" +
                "}").when().delete("/users");
        assertEquals(200, statusCode);
        String returnStringThree = response.getBody().asString();
        assertEquals("ERROR: User testuser1234 not found", returnStringThree);

    }

    @Test
    public void testThree(){
        Response response = RestAssured.given().body("" +
                "{" +
                "\"username\" : \"testuser1234,\n" +
                "\"email\" : \"yungtesta@test.com\",\n" +
                "\"password\" : \"pass\",\n" +
                "}").when().post("/users");
        int statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        String returnString = response.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("testuser1234", retObj.get("username"));
        }catch(JSONException e){
            e.printStackTrace();
        }
        Response responseTwo = RestAssured.given().body("" +
                "{" +
                "\"username\" : \"testuser123456,\n" +
                "\"email\" : \"yungtesta@testagain.com\",\n" +
                "\"password\" : \"pass\",\n" +
                "}").when().post("/users");
        statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        returnString = responseTwo.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("testuser123456", retObj.get("username"));
        }catch(JSONException e){
            e.printStackTrace();
        }
        Response responseThree = RestAssured.given().when().post("/follow?username=testuser1234&toFollow=testuser123456");
        statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        returnString = response.getBody().asString();
        assertEquals("User testuser123456 followed", returnString);
        Response responseFour = RestAssured.given().when().post("/users/testuser1234");
        statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        returnString = response.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("user123456", ((UserInfo)retObj.getJSONArray("following").get(0)).getUsername());
        }catch(JSONException e){
            e.printStackTrace();
        }

    }

    @Test
    public void testFour(){
        Response response = RestAssured.given().body("" +
                "{" +
                "\"username\" : \"testuser1234,\n" +
                "\"email\" : \"yungtesta@test.com\",\n" +
                "\"password\" : \"pass\",\n" +
                "}").when().post("/users");
        int statusCode = response.getStatusCode();
        assertEquals(200, statusCode);
        String returnString = response.getBody().asString();
        try{
            JSONArray ret = new JSONArray(returnString);
            JSONObject retObj = ret.getJSONObject(ret.length()-1);
            assertEquals("testuser1234", retObj.get("username"));
        }catch(JSONException e){
            e.printStackTrace();
        }
        Response responseTwo = RestAssured.given().when().post("/login?username=testuser1234&password=pass");
        statusCode = responseTwo.getStatusCode();
        assertEquals(200, statusCode);
        returnString = responseTwo.getBody().asString();
        assertEquals("Login successful", returnString);
        Response responseThree = RestAssured.given().when().get("/login?username=testuser1234&password=notpass");
        statusCode = responseThree.getStatusCode();
        assertEquals(200, statusCode);
        returnString = responseThree.getBody().asString();
        assertEquals("Login failed", returnString);
        RestAssured.given().when().delete("/users/testuser1234");
        Response responseFour = RestAssured.given().when().get("/login?username=testuser1234&password=pass");
        statusCode = responseFour.getStatusCode();
        assertEquals(200, statusCode);
        returnString = responseFour.getBody().asString();
        assertEquals("Login failed", returnString);


    }


}

