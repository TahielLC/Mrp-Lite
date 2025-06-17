const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// Helper para peticiones HTTP
function realizarPeticion(method, url, body = null) {
  try {
    console.log(`[LOG] Realizando petición ${method} a ${url}`);
    if (body) {
      console.log(`[LOG] Cuerpo de la petición: ${JSON.stringify(body)}`);
    }
    const opts = method === "POST" || method === "PUT" ? { json: body } : {};
    const res = request(method, url, opts);
    // console.log(
    //  `[LOG] Respuesta recibida: ${res.statusCode} - ${res.getBody("utf8")}`
    //);
    return {
      status: res.statusCode,
      ...JSON.parse(res.getBody("utf8")),
    };
  } catch (err) {
    console.error(`[ERROR] ${method} ${url} ->`, err.message);
    throw err;
  }
}

// Escenario: Seleccionar taller pertinente a producto
Given("el {string}", function (productoNombre) {
  console.log(`[LOG] Obteniendo información del producto: ${productoNombre}`);
  const res = realizarPeticion(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      productoNombre.trim()
    )}`
  );
  if (res.status === 200) {
    console.log(`[LOG] Producto encontrado: ${JSON.stringify(res.data)}`);
    this.producto = res.data;
  } else {
    console.log(
      `[LOG] Producto no encontrado. Respuesta: ${JSON.stringify(res)}`
    );
    this.response = res;
  }
});

Given("la lista de talleres ordenada alfabéticamente por código", function () {
  console.log("[LOG] Preparando para obtener la lista de talleres.");
});

// Paso para el primer escenario
When(
  "se solicita recuperar el primer taller que cumple con la condición de fabricación",
  function () {
    console.log(
      `[LOG] Solicitando el primer taller para el producto con ID: ${this.producto?.id}`
    );
    if (!this.response) {
      this.response = realizarPeticion(
        "GET",
        `http://mrpbackend:8080/talleres/planificacion/producto/${this.producto.id}/primero`
      );
    }
  }
);

// Paso para el segundo escenario
When("se solicita recuperar la lista de talleres pertinentes", function () {
  console.log(
    `[LOG] Solicitando lista de talleres para el producto con ID: ${this.producto?.id}`
  );
  if (!this.response) {
    this.response = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/talleres/planificacion/producto/${this.producto.id}`
    );
    this.talleresRecibidos = Array.isArray(this.response.data)
      ? this.response.data.map((t) => t.codigo)
      : [];
    console.log(
      `[LOG] Lista de talleres recibidos: ${JSON.stringify(
        this.talleresRecibidos
      )}`
    );
  }
});

// Verificación de un solo taller
Then(
  "se obtiene el el {string} con {int} y {string}",
  function (codigoEsperado, expectedStatus, expectedMessage) {
    console.log(`[LOG] Verificando taller con código: ${codigoEsperado}`);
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

// Verificación de la lista de talleres
Then(
  "se obtiene la lista de {string} con {int} y {string}",
  function (listaEsperada, statusCode, mensajeEsperado) {
    console.log(
      `[LOG] Verificando lista de talleres esperada: ${listaEsperada}`
    );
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
