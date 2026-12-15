package com.khalidlatif.banking;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class BankingApiIntegrationTest {
 @Autowired MockMvc mvc; final ObjectMapper json=new ObjectMapper();
 MockHttpServletRequestBuilder req(MockHttpServletRequestBuilder b){return b.header("X-API-Key","test-key");}
 long createAccount(String name,String currency) throws Exception {
  String body=mvc.perform(req(post("/api/accounts")).contentType(MediaType.APPLICATION_JSON)
   .content("{\"ownerName\":\""+name+"\",\"email\":\""+name.toLowerCase()+"@example.com\",\"currency\":\""+currency+"\"}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  return json.readTree(body).get("id").asLong();}
 void deposit(long id,String amt) throws Exception {
  mvc.perform(req(post("/api/accounts/"+id+"/deposit")).contentType(MediaType.APPLICATION_JSON)
   .content("{\"amount\":"+amt+"}")).andExpect(status().isOk());}
 String balance(long id) throws Exception {
  String body=mvc.perform(req(get("/api/accounts/"+id))).andExpect(status().isOk())
   .andReturn().getResponse().getContentAsString();
  return String.format("%.2f",json.readTree(body).get("balance").asDouble());}
 @Test void createDepositAndReadBalance() throws Exception {
  long a=createAccount("Alice","EUR");deposit(a,"100.00");
  org.junit.jupiter.api.Assertions.assertEquals("100.00",balance(a));}
 @Test void withdrawInsufficientFundsRollsBack() throws Exception {
  long a=createAccount("Bob","EUR");deposit(a,"20.00");
  mvc.perform(req(post("/api/accounts/"+a+"/withdraw")).contentType(MediaType.APPLICATION_JSON)
   .content("{\"amount\":50.00}")).andExpect(status().isUnprocessableEntity());
  org.junit.jupiter.api.Assertions.assertEquals("20.00",balance(a));}
 @Test void transferWritesBalancedLedger() throws Exception {
  long a=createAccount("Carol","EUR"),b=createAccount("Dave","EUR");deposit(a,"200.00");
  mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-ledger-1")
   .contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":75.50}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.type").value("TRANSFER"));
  org.junit.jupiter.api.Assertions.assertEquals("124.50",balance(a));
  org.junit.jupiter.api.Assertions.assertEquals("75.50",balance(b));
  mvc.perform(req(get("/api/accounts/"+a+"/transactions")))
   .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].direction").value("DEBIT"));
  mvc.perform(req(get("/api/accounts/"+b+"/transactions")))
   .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].direction").value("CREDIT"));}
 @Test void idempotentReplayDoesNotDoubleCharge() throws Exception {
  long a=createAccount("Eve","EUR"),b=createAccount("Frank","EUR");deposit(a,"100.00");
  String payload="{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":40.00}";
  String first=mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-replay-1")
   .contentType(MediaType.APPLICATION_JSON).content(payload)).andExpect(status().isCreated())
   .andReturn().getResponse().getContentAsString();
  String second=mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-replay-1")
   .contentType(MediaType.APPLICATION_JSON).content(payload)).andExpect(status().isCreated())
   .andReturn().getResponse().getContentAsString();
  org.junit.jupiter.api.Assertions.assertEquals(json.readTree(first).get("id").asLong(),json.readTree(second).get("id").asLong());
  org.junit.jupiter.api.Assertions.assertEquals("60.00",balance(a));}
 @Test void idempotencyKeyConflictIs409() throws Exception {
  long a=createAccount("Grace","EUR"),b=createAccount("Heidi","EUR");deposit(a,"100.00");
  mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-conflict-1")
   .contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":10.00}"))
   .andExpect(status().isCreated());
  mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-conflict-1")
   .contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":11.00}"))
   .andExpect(status().isConflict());}
 @Test void rejectsSameAccountCurrencyMismatchAndMissingKey() throws Exception {
  long a=createAccount("Ivan","EUR"),b=createAccount("Judy","USD");deposit(a,"100.00");
  mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-same-1")
   .contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+a+",\"amount\":1.00}"))
   .andExpect(status().isUnprocessableEntity());
  mvc.perform(req(post("/api/transfers")).header("Idempotency-Key","tx-fx-1")
   .contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":1.00}"))
   .andExpect(status().isUnprocessableEntity());
  mvc.perform(req(post("/api/transfers")).contentType(MediaType.APPLICATION_JSON)
   .content("{\"sourceAccountId\":"+a+",\"destinationAccountId\":"+b+",\"amount\":1.00}"))
   .andExpect(status().isUnprocessableEntity());}
 @Test void validationAndApiKeyRequired() throws Exception {
  long a=createAccount("Karl","EUR");
  mvc.perform(req(post("/api/accounts/"+a+"/deposit")).contentType(MediaType.APPLICATION_JSON)
   .content("{\"amount\":-5}")).andExpect(status().isBadRequest());
  mvc.perform(get("/api/accounts/"+a)).andExpect(status().isUnauthorized());}
}
