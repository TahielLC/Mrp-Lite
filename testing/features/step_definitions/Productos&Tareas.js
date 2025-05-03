const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

// ESCENARIO: Nuevo producto sin tareas
Given("que se ingresa el nuevo producto con {string}", function (nombre) {
  this.nombre = nombre;
  this.tareas = [];
});

When("presiono el botón de guardar de tareas", function () {
  try {
    const newTarea = {
      nombre: this.nombre,
      tareas: this.tareas,
    };

    const postResponse = request("POST", "http://mrpbackend:8080/productos", {
      json: newTarea,
    });

    this.response = {
      status: postResponse.statusCode,
      message: postResponse.getBody("utf8"),
    };
  } catch (error) {
    console.error("Error al guardar producto:", error);
    this.response = {
      status: 500,
      message: JSON.stringify({ error: error.message }),
    };
  }
});

// Corregimos la definición del paso para que coincida EXACTAMENTE con el feature
Then(
  "se espera el siguiente {int} con {string} para tarea",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);

    // Verificamos que this.response.message no sea undefined antes de parsearlo
    if (!this.response.message) {
      assert.fail("La respuesta no contiene un mensaje");
    }

    try {
      const parsed = JSON.parse(this.response.message);

      // Verificamos que parsed tenga la propiedad data
      if (parsed.data === undefined) {
        assert.fail(
          `La respuesta no contiene la propiedad 'data'. Respuesta completa: ${JSON.stringify(
            parsed
          )}`
        );
      }

      assert.strictEqual(
        parsed.data,
        expectedMessage,
        `Esperaba data "${expectedMessage}" pero recibí "${parsed.data}"`
      );
    } catch (e) {
      assert.fail(
        `Error al parsear la respuesta: ${e.message}. Respuesta recibida: ${this.response.message}`
      );
    }
  }
);

// ESCENARIO: Agregar tareas a los talleres existente
Given(
  "que existen los talleres cuando se agrega la tarea con {string}, {int}, {int} y {string} para el producto {string}",
  function (nombreTarea, orden, tiempo, tipoEquipo, nombreProducto) {
    // 1) Intento traer el producto
    let resProd = request(
      "GET",
      `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
        nombreProducto
      )}`
    );
    let prodBody = JSON.parse(resProd.getBody("utf8"));

    // 2) Si no existe, lo creo
    if (!prodBody.data) {
      request("POST", "http://mrpbackend:8080/productos", {
        json: { nombre: nombreProducto, tareas: [] },
      });
      // —> ¡Aquí VA el RE-GET para refrescar prodBody!
      resProd = request(
        "GET",
        `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
          nombreProducto
        )}`
      );
      prodBody = JSON.parse(resProd.getBody("utf8"));
    }

    // Ahora sí data está garantizado
    const producto = prodBody.data;

    // 3) Obtener (o crear) el TipoEquipo
    let resTipo = request(
      "GET",
      `http://mrpbackend:8080/tipoEquipo/nombre/${encodeURIComponent(
        tipoEquipo
      )}`
    );
    let tipoBody = JSON.parse(resTipo.getBody("utf8"));
    if (!tipoBody.data) {
      const resCreate = request("POST", "http://mrpbackend:8080/tipoEquipo", {
        json: { nombre: tipoEquipo },
      });
      tipoBody = JSON.parse(resCreate.getBody("utf8"));
    }
    const tipoObj = tipoBody.data;

    // 4) Añadir la nueva tarea
    producto.tareas = producto.tareas || [];
    producto.tareas.push({
      nombre: nombreTarea,
      orden: orden,
      tiempo: tiempo,
      tipoEquipo: { id: tipoObj.id },
    });

    // 5) Lo dejamos listo para el PUT
    this.producto = producto;
  }
);

When("presiono el botón de guardar tarea", function () {
  try {
    // Hacemos PUT a Productos con la tarea completa
    const res = request("PUT", "http://mrpbackend:8080/productos", {
      json: this.producto,
    });

    this.response = {
      status: res.statusCode,
      body: JSON.parse(res.getBody("utf8")),
    };
  } catch (error) {
    console.error("Error al guardar tarea:", error);
    this.response = {
      status: 500,
      body: { error: error.message },
    };
  }
});

Then(
  "se espera el siguiente {int} con {string} para el producto",
  function (expectedStatus, expectedMessage) {
    // 1) Verificamos el status HTTP
    assert.strictEqual(this.response.status, expectedStatus);

    // 2) Ya tenemos el cuerpo parseado en `body`
    if (!this.response.body) {
      assert.fail("La respuesta no contiene un body");
    }

    // 3) Comprobamos body.message o body.data según corresponda
    if (this.response.body.message !== undefined) {
      assert.strictEqual(
        this.response.body.message,
        expectedMessage,
        `Esperaba message "${expectedMessage}" pero recibí "${this.response.body.message}"`
      );
    } else if (this.response.body.data !== undefined) {
      assert.strictEqual(
        this.response.body.data,
        expectedMessage,
        `Esperaba data "${expectedMessage}" pero recibí "${this.response.body.data}"`
      );
    } else {
      assert.fail(
        `La respuesta no contiene ni message ni data. Respuesta: ${JSON.stringify(
          this.response.body
        )}`
      );
    }
  }
);
