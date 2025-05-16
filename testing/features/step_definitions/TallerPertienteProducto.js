const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// Helper para peticiones HTTP
function realizarPeticion(method, url, body = null) {
  try {
    const opts = method === "POST" || method === "PUT" ? { json: body } : {};
    const res = request(method, url, opts);
    return {
      status: res.statusCode,
      ...JSON.parse(res.getBody("utf8")),
    };
  } catch (err) {
    console.error(`${method} ${url} ->`, err.message);
    throw err;
  }
}

/// Escenario: Seleccionar taller pertinente a producto
Given("el {string}", function (productoNombre) {
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      productoNombre.trim()
    )}`
  );
  if (res.status === 200) {
    // caso producto existente
    this.producto = res.data;
  } else {
    // caso producto NO existente: guardo la respuesta para el Then
    this.response = res;
  }
});

Given("la lista de talleres ordenada alfabéticamente por código", function () {
  // Preparamos la URL genérica y obtendremos la lista cuando se solicite
  // No hacemos nada aquí; uso este step para legibilidad
});

// PASO PARA EL PRIMER ESCENARIO
When(
  "se solicita recuperar el primer taller que cumple con la condición de fabricación",
  function () {
    // Llamamos al endpoint dedicado al primer taller
    if (!this.response) {
      this.response = realizarPeticion(
        "GET",
        `http://mrpbackend:8080/talleres/planificacion/producto/${this.producto.id}/primero`
      );
    }
  }
);

// PASO PARA EL SEGUNDO ESCENARIO
When("se solicita recuperar la lista de talleres pertinentes", function () {
  if (!this.response) {
    this.response = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/talleres/planificacion/producto/${this.producto.id}`
    );
    // Guardamos solo los códigos para comparar
    this.talleresRecibidos = Array.isArray(this.response.data)
      ? this.response.data.map((t) => t.codigo)
      : [];
  }
});

// VERIFICACIÓN DE UN SOLO TALLER
Then(
  "se obtiene el el {string} con {int} y {string}",
  function (codigoEsperado, expectedStatus, expectedMessage) {
    assert.strictEqual(
      this.response.status,
      expectedStatus,
      `Esperaba status ${expectedStatus} pero recibí ${this.response.status}`
    );

    if (expectedStatus === 200) {
      const taller = this.response.data;
      assert.ok(taller && taller.codigo, "No se devolvió un taller válido");
      assert.strictEqual(
        taller.codigo,
        codigoEsperado,
        `Esperaba taller ${codigoEsperado} pero recibí ${taller.codigo}`
      );
      assert.strictEqual(
        this.response.message,
        expectedMessage,
        `Esperaba message "${expectedMessage}" pero recibí "${this.response.message}"`
      );
    } else {
      assert.strictEqual(
        this.response.message,
        expectedMessage,
        `Esperaba mensaje "${expectedMessage}" pero recibí "${this.response.message}"`
      );
    }
  }
);

// VERIFICACIÓN DE LA LISTA DE TALLERES
Then(
  "se obtiene la lista de {string} con {int} y {string}",
  function (listaEsperada, statusCode, mensajeEsperado) {
    assert.strictEqual(
      this.response.status,
      statusCode,
      `Esperaba status ${statusCode} pero recibí ${this.response.status}`
    );
    assert.strictEqual(
      this.response.message,
      mensajeEsperado,
      `Esperaba message "${mensajeEsperado}" pero recibí "${this.response.message}"`
    );

    if (statusCode === 200) {
      // Normalizamos la lista esperada
      const esperado = listaEsperada
        .replace(/^[\[]|[\]]$/g, "")
        .split(",")
        .map((s) => s.trim());
      assert.deepStrictEqual(
        this.talleresRecibidos,
        esperado,
        `Esperaba lista ${JSON.stringify(
          esperado
        )} pero recibí ${JSON.stringify(this.talleresRecibidos)}`
      );
    }
  }
);
