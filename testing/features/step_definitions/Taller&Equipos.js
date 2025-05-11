const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// Función auxiliar para hacer peticiones HTTP de forma más simple
function realizarPeticion(method, url, body = null) {
  try {
    if (method === "POST" || method === "PUT") {
      const response = request(method, url, {
        json: body,
      });
      return {
        status: response.statusCode,
        ...JSON.parse(response.getBody("utf8")),
      };
    } else {
      const response = request(method, url);
      return {
        status: response.statusCode,
        ...JSON.parse(response.getBody("utf8")),
      };
    }
  } catch (error) {
    console.error(`Error en petición ${method} ${url}:`, error.message);
    throw error;
  }
}

// ESCENARIO: Nuevo taller sin equipos
Given(
  "que se ingresa el nuevo taller con {string} y {string}",
  function (codigo, nombre) {
    this.taller = JSON.stringify({
      codigo: codigo,
      nombre: nombre,
      equipos: [],
    });
  }
);

When("presiono el botón de guardar de taller", function () {
  this.response = realizarPeticion(
    "POST",
    "http://mrpbackend:8080/talleres",
    JSON.parse(this.taller)
  );
});

Then(
  "se espera el siguiente {int} con la {string} para taller",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);
    assert.strictEqual(
      this.response.data,
      expectedMessage,
      `Esperaba data "${expectedMessage}" pero recibí "${this.response.data}"`
    );
  }
);

// ESCENARIO: Agregar equipos a los talleres existente
Given(
  "que existen los talleres cuando se agrega el equipo con {string} del {string} y {int} al taller {string}",
  function (codigoEquipo, tipoEquipo, capacidad, codigoTaller) {
    // Obtener taller existente
    const resTaller = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/talleres/codigo/${codigoTaller}`
    );

    // Obtener tipo de equipo
    const nombreUrl = encodeURIComponent(tipoEquipo.trim());
    const resTipo = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/tipoEquipo/nombre/${nombreUrl}`
    );

    // Preparar taller con nuevo equipo
    const taller = {
      id: resTaller.data.id,
      codigo: codigoTaller,
      nombre: resTaller.data.nombre,
      equipos: resTaller.data.equipos || [],
    };

    // Agregar nuevo equipo
    taller.equipos.push({
      codigo: codigoEquipo,
      capacidad: capacidad,
      tipoEquipo: {
        id: resTipo.data.id,
      },
    });

    this.taller = JSON.stringify(taller);
  }
);

When("presiono el botón de guardar equipo", function () {
  this.response = realizarPeticion(
    "PUT",
    "http://mrpbackend:8080/talleres",
    JSON.parse(this.taller)
  );
});

Then(
  "se espera el siguiente {int} con la {string} para equipo",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);
    assert.strictEqual(
      this.response.message,
      expectedMessage,
      `Esperaba message "${expectedMessage}" pero recibí "${this.response.message}"`
    );
  }
);
