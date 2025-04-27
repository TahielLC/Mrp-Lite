const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

let currentCliente = {};
let apiResponse = {};

Given(
  "que se ingresa el cliente con {string}, {int}",
  function (razonSocial, cuit) {
    currentCliente = { razonSocial, cuit };
  }
);

When("presiono el botón de guardar", function () {
  try {
    const res = request("POST", "http://mrpbackend:8080/cliente", {
      json: currentCliente,
    });

    apiResponse = {
      status: res.statusCode,
      data: res.getBody("utf8"), // no lo parsees como JSON
    };
  } catch (error) {
    console.error("Error al hacer la solicitud:", error.message);
    throw error;
  }
});

Then(
  "se espera el siguiente {int} con la cosa {string}",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(
      apiResponse.status,
      expectedStatus,
      `Esperaba status ${expectedStatus} pero recibí ${apiResponse.status}`
    );
    assert.strictEqual(
      apiResponse.data,
      expectedMessage,
      `Esperaba mensaje "${expectedMessage}" pero recibí "${apiResponse.data}"`
    );
  }
);
