import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.Epic;
import io.qameta.allure.restassured.AllureRestAssured;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("Dog API")
public class DogApiTest {

  @BeforeAll
  public static void setup() {
    RestAssured.baseURI = "https://dog.ceo/api";
    RestAssured.filters(new AllureRestAssured());
  }

  @Test
  @DisplayName("Validar listagem de todas as raças")
  @Step("Listar todas as raças de cães")
  public void testListAllBreeds() {
    Allure.addAttachment("Test", "text/plain", "test");
    given()
        .contentType(ContentType.JSON)
    .when()
        .get("/breeds/list/all")
    .then()
        .log().all()
        .statusCode(200)
        .body("status", equalTo("success"))
        .body("message", notNullValue());
  }

  @Test
  @DisplayName("Validar busca de imagens por raça específica (Husky)")
  @Step("Buscar imagens da raça Husky")
  public void testGetBreedImages() {
    String breed = "husky";
    given()
        .pathParam("breed", breed)
    .when()
        .get("/breed/{breed}/images")
    .then()
        .log().all()
        .statusCode(200)
        .body("status", equalTo("success"))
        .body("message", hasItem(containsString("husky")));
  }

  @Test
  @DisplayName("Validar erro ao buscar raça inexistente")
  @Step("Buscar imagens de raça inexistente")
  public void testGetInvalidBreedImages() {
    String invalidBreed = "gato";

    given()
        .pathParam("breed", invalidBreed)
    .when()
        .get("/breed/{breed}/images")
    .then()
        .log().all()
        .statusCode(404)
        .body("status", equalTo("error"))
        .body("message", equalTo("Breed not found (main breed does not exist)"))
        .body("code", equalTo(404));
  }

  @Test
  @DisplayName("Validar retorno de imagem aleatória")
  @Step("Obter imagem aleatória de cão")
  public void testGetRandomImage() {
    given()
    .when()
        .get("/breeds/image/random")
    .then()
        .log().all()
        .statusCode(200)
        .body("status", equalTo("success"))
        .body("message", containsString("https://images.dog.ceo/breeds/"));
  }
}