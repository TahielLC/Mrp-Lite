const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// Función auxiliar para peticiones HTTP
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

// Escenario: Nuevo producto sin tareas
Given("que se ingresa el nuevo producto con {string}", function (nombre) {
  this.producto = JSON.stringify({ nombre: nombre, tareas: [] });
});

When("presiono el botón de guardar de producto", function () {
  this.response = realizarPeticion(
    "POST",
    "http://mrpbackend:8080/productos",
    JSON.parse(this.producto)
  );
});

Then(
  "se espera el siguiente {int} con {string} para tarea",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);
    const mensaje = this.response.message || this.response.data;
    assert.strictEqual(
      mensaje,
      expectedMessage,
      `Esperaba mensaje "${expectedMessage}" pero recibí "${mensaje}"`
    );
  }
);

// Escenario: Agregar tareas a un producto existente
Given(
  "que existen los talleres cuando se agrega la tarea con {string}, {int}, {int} y {string} para el producto {string}",
  function (nombreTarea, orden, tiempo, tipoEquipo, nombreProducto) {
    // 1) Obtener producto
    const resProd = realizarPeticion(
      "GET",
      "http://mrpbackend:8080/productos/nombre/" +
        encodeURIComponent(nombreProducto.trim())
    );
    assert.strictEqual(
      resProd.status,
      200,
      `Producto "${nombreProducto}" no existe`
    );

    // 2) Obtener tipo de equipo
    const resTipo = realizarPeticion(
      "GET",
      "http://mrpbackend:8080/tipoEquipo/nombre/" +
        encodeURIComponent(tipoEquipo.trim())
    );
    assert.strictEqual(
      resTipo.status,
      200,
      `TipoEquipo "${tipoEquipo}" no existe`
    );

    // 3) Construir el payload: partimos del producto existente
    const producto = {
      id: resProd.data.id,
      nombre: resProd.data.nombre,
      tareas: resProd.data.tareas || [],
    };

    // 4) Agregar la tarea nueva
    producto.tareas.push({
      nombre: nombreTarea,
      orden: orden,
      tiempo: tiempo,
      tipoEquipo: { id: resTipo.data.id },
    });

    this.producto = JSON.stringify(producto);
  }
);

When("presiono el botón de guardar tarea", function () {
  this.response = realizarPeticion(
    "PUT",
    "http://mrpbackend:8080/productos",
    JSON.parse(this.producto)
  );
});

Then(
  "se espera el siguiente {int} con {string} para el producto",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);
    const mensaje = this.response.message || this.response.data;
    assert.strictEqual(
      mensaje,
      expectedMessage,
      `Esperaba mensaje "${expectedMessage}" pero recibí "${mensaje}"`
    );
  }
);
