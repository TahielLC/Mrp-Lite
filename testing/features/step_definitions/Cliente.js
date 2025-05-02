const assert = require("assert");
const { Given, When, Then } = require("cucumber");

const request = require("sync-request");

Given(
  "que se ingresa el cliente con {string}, {int}",
  function (razonSocial, cuit) {
    this.razonSocial = razonSocial;
    this.cuit = cuit;
  }
);

When("presiono el botón de guardar cliente", async function () {
  try {
    const newCliente = {
      razonSocial: this.razonSocial,
      cuit: this.cuit,
      nombre: this.razonSocial, // Usar razonSocial como nombre
    };

    //console.log("Enviando cliente:", JSON.stringify(newCliente));

    const postResponse = request("POST", "http://mrpbackend:8080/cliente", {
      json: newCliente,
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
    console.error("Error al guardar cliente:", error);
    throw error;
  }
});

Then(
  "se espera el siguiente {int} con la cosa {string}",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);

    const parsedResponse = JSON.parse(this.response.message);
    assert.strictEqual(parsedResponse.message, expectedMessage);
  }
);
