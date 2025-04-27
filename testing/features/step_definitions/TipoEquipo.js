const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

let currentEquipo = {};
let apiResponse = {};

Given("que se ingresa el tipo de equipo con {string}", function (nombre) {
  currentEquipo = { nombre };
});
When("presiono el botón de guardar de tipo equipo", function () {
  try {
    const res = request("POST", "http://mrpbackend:8080/tipoEquipo", {
      json: currentEquipo,
    });
    console.log("Status de respuesta:", res.statusCode);
    console.log("Body de respuesta:", res.getBody("utf8"));

    apiResponse = {
      status: res.statusCode,
      data: res.getBody("utf8"),
    };
  } catch (error) {
    console.error("Error en request:", error);
    throw error;
  }
});

Then(
  "se espera el siguiente {int} con la {string}",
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
