const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

Given("que se ingresa el tipo de equipo con {string}", function (nombre) {
  this.nombre = nombre;
});
When("presiono el botón de guardar de tipo equipo", function () {
  try {
    const newTipoEquipo = {
      nombre: this.nombre,
    };

    //console.log("Enviando cliente:", JSON.stringify(newCliente));

    const postResponse = request("POST", "http://mrpbackend:8080/tipoEquipo", {
      json: newTipoEquipo,
    });

    this.response = {
      status: postResponse.statusCode,
      message: postResponse.getBody("utf8"),
    };

    console.log(
      "Respuesta recibida:",
      this.response.status,
      this.response.message
    );
  } catch (error) {
    console.error("Error al guardar TipoEquipo:", error);
    throw error;
  }
});

Then(
  "se espera el siguiente {int} con la {string}",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);

    const parsedResponse = JSON.parse(this.response.message);
    assert.strictEqual(parsedResponse.message, expectedMessage);
  }
);
