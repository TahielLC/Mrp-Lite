const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

const Estado = {
  PENDIENTE: "PENDIENTE",
  PLANIFICADO: "PLANIFICADO",
  NO_PLANIFICABLE: "NO_PLANIFICABLE",
  FINALIZADO: "FINALIZADO",
};

// ESCENARIO: Generar nuevos pedidos de fabricación
//Existe el producto con nombre
Given("que existe el {string}", function (nombreProducto) {
  // 1) Intento traer el producto
  let resProd = request(
    "GET",
    `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
      nombreProducto
    )}`
  );
  let bodyProd = JSON.parse(resProd.getBody("utf8"));

  // 2) Si no existe, lo creo
  if (!bodyProd.data) {
    request("POST", "http://mrpbackend:8080/productos", {
      json: { nombre: nombreProducto, tareas: [] },
    });
    // —> Re-GET para refrescar bodyProd
    resProd = request(
      "GET",
      `http://mrpbackend:8080/productos/nombre/${encodeURIComponent(
        nombreProducto
      )}`
    );
    bodyProd = JSON.parse(resProd.getBody("utf8"));
  }

  this.producto = bodyProd.data;
});

Given("el cliente con {int}", function (cuit) {
  // Intento GET /cliente/{cuit}
  let resCli = request("GET", `http://mrpbackend:8080/cliente/cuit/${cuit}`);
  let bodyCli = JSON.parse(resCli.getBody("utf8"));

  // Si no existe, lo creo
  if (!bodyCli.data) {
    request("POST", "http://mrpbackend:8080/cliente", {
      json: { razonSocial: `Cliente ${cuit}`, cuit: cuit },
    });
    // Re-GET para refrescar
    resCli = request("GET", `http://mrpbackend:8080/cliente/cuit/${cuit}`);
    bodyCli = JSON.parse(resCli.getBody("utf8"));
  }

  // Ya tenemos el objeto Cliente completo
  this.cliente = bodyCli.data;
});

When(
  "se solicita generar un pedido al cliente {int} con fecha de pedido {string} para entregar en la fecha {string} la cantidad de {int} del producto {string}",
  function (cuit, fechaPedido, fechaEntrega, cantidad, producto) {
    //aca arme el json del pedido (O sea arme el pedido)
    // Analizando tu código backend, veo que probablemente necesites enviar el objeto completo
    // pero con referencias correctas a objetos existentes
    const pedido = {
      fecha_pedido: fechaPedido,
      fecha_entrega: fechaEntrega,
      cantidad: cantidad,
      clientes: {
        id: this.cliente.id,
        cuit: this.cliente.cuit,
        razonSocial: this.cliente.razonSocial,
      },
      productos: {
        id: this.producto.id,
        nombre: this.producto.nombre,
      },
    };

    try {
      //Hacemos el post para crear el pedido
      const res = request("POST", "http://mrpbackend:8080/pedidos", {
        json: pedido,
      });

      // 3) Guardamos status y body parseado para el Then
      this.response = {
        status: res.statusCode,
        body: JSON.parse(res.getBody("utf8")),
      };
    } catch (error) {
      console.error("Error al crear el pedido:", error.message);
      console.error(
        "Response body:",
        error.body ? error.body.toString() : "No body"
      );
      this.response = {
        status: 500,
        body: { data: "Error al crear el pedido", message: error.message },
      };
    }
  }
);

Then(
  "se obtiene el siguiente {int} con la {string} para pedido",
  function (expectedStatus, expectedMessage) {
    // 1) Verificamos el status HTTP
    assert.strictEqual(this.response.status, expectedStatus);

    // 2) Verificamos el formato de respuesta
    const body = this.response.body;

    // 3) Verificamos que se ha creado el pedido correctamente
    // Comprobamos que el mensaje está en body.message en lugar de body.data
    // O verificamos que body.data contiene un objeto PedidoFabricacion con un ID válido
    if (body.message) {
      assert.strictEqual(
        body.message,
        expectedMessage,
        `Esperaba message "${expectedMessage}" pero recibí "${body.message}"`
      );
    } else {
      // Alternativa: verificar que tenemos un objeto pedido con ID válido
      assert.ok(
        body.data && body.data.id,
        `Esperaba un pedido con ID pero recibí ${JSON.stringify(body.data)}`
      );
      console.log(`Pedido creado correctamente con ID: ${body.data.id}`);
    }
  }
);
