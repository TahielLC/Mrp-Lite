const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// ESCENARIO: Nuevo taller sin equipos
Given(
  "que se ingresa el nuevo taller con {string} y {string}",
  function (codigo, nombre) {
    this.codigo = codigo;
    this.nombre = nombre;
    this.equipos = [];
  }
);

When("presiono el botón de guardar de taller", function () {
  try {
    const newTaller = {
      codigo: this.codigo,
      nombre: this.nombre,
      equipos: this.equipos,
    };

    const postResponse = request("POST", "http://mrpbackend:8080/talleres", {
      json: newTaller,
    });

    this.response = {
      status: postResponse.statusCode,
      message: postResponse.getBody("utf8"),
    };
  } catch (error) {
    console.error("Error al guardar taller vacío:", error);
    throw error;
  }
});

Then(
  "se espera el siguiente {int} con la {string} para taller",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);

    const parsed = JSON.parse(this.response.message);
    assert.strictEqual(
      parsed.data,
      expectedMessage,
      `Esperaba data "${expectedMessage}" pero recibí "${parsed.data}"`
    );
  }
);

// ESCENARIO: Agregar equipos a los talleres existente
Given(
  "que existen los talleres cuando se agrega el equipo con {string} del {string} y {int} al taller {string}",
  function (codigoEquipo, tipoEquipo, capacidad, codigoTaller) {
    // 1) Traigo el Taller
    const resTaller = request(
      "GET",
      `http://mrpbackend:8080/talleres/codigo/${encodeURIComponent(
        codigoTaller
      )}`
    );
    const taller = JSON.parse(resTaller.getBody("utf8")).data;

    // 2) Intento el GET del TipoEquipo
    let resTipo = request(
      "GET",
      `http://mrpbackend:8080/tipoEquipo/nombre/${encodeURIComponent(
        tipoEquipo
      )}`
    );
    let tipoBody = JSON.parse(resTipo.getBody("utf8"));

    let tipoObj;
    if (!tipoBody.data) {
      // 3) Si no existe, lo creo y uso la respuesta del POST
      const resCreate = request("POST", "http://mrpbackend:8080/tipoEquipo", {
        json: { nombre: tipoEquipo },
      });
      const createBody = JSON.parse(resCreate.getBody("utf8"));
      tipoObj = createBody.data; // aquí estará { id: X, nombre: "…” }
    } else {
      tipoObj = tipoBody.data;
    }

    // 4) Preparo el objeto Taller con el nuevo equipo
    taller.equipos = taller.equipos || [];
    taller.equipos.push({
      codigo: codigoEquipo,
      capacidad: capacidad,
      tipoEquipo: { id: tipoObj.id },
    });

    // 5) Lo guardo para el When
    this.tallerActualizado = taller;
  }
);

When("presiono el botón de guardar equipo", function () {
  // Hacemos PUT a /talleres con el Taller completo (incluye equipos nuevos)
  const resPut = request("PUT", "http://mrpbackend:8080/talleres", {
    json: this.tallerActualizado,
  });
  this.response = {
    status: resPut.statusCode,
    body: JSON.parse(resPut.getBody("utf8")),
  };
});

Then(
  "se espera el siguiente {int} con la {string} para equipo",
  function (expectedStatus, expectedMessage) {
    // 1) Verificamos el status HTTP
    assert.strictEqual(this.response.status, expectedStatus);

    // 2) Ya tenemos el cuerpo parseado en `body`, así que comprobamos `body.message`
    assert.strictEqual(
      this.response.body.message,
      expectedMessage,
      `Esperaba message "${expectedMessage}" pero recibí "${this.response.body.message}"`
    );
  }
);
