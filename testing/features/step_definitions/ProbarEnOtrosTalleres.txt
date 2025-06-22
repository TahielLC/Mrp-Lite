const assert = require("assert");
const { Given, When, Then } = require("cucumber");
const request = require("sync-request");

function realizarPeticion(method, url, body = null) {
  //console.log(`>>> ${method} ${url}`);
  const opts = ["POST", "PUT"].includes(method) ? { json: body } : {};
  const res = request(method, url, opts);
  const text = res.getBody("utf8");
  //console.log(`<<< ${res.statusCode} ${text}`);
  return { status: res.statusCode, ...JSON.parse(text) };
}

Given(
  'que existe al menos un pedido con estadoPedido="NO_PLANIFICABLE"',
  function () {
    const res = realizarPeticion("GET", "http://mrpbackend:8080/pedidos");
    assert.strictEqual(res.status, 200, "No pude listar pedidos");
    const noPlan = res.data.find((p) => p.estadoPedido === "NO_PLANIFICABLE");
    assert.ok(noPlan, "No hay pedidos en estado NO_PLANIFICABLE");
    this.pedido = noPlan;
    console.log(
      `→ Pedido encontrado ID=${noPlan.id}, entrega=${noPlan.fecha_entrega}`
    );
  }
);

Given("tomado el primer pedido NO_PLANIFICABLE de la lista", function () {
  // ya lo guardamos en this.pedido
  this.pedidoId = this.pedido.id;
});

Given(
  "tomando como base de planificación la fecha de entrega del pedido",
  function () {
    // res.data.fecha_entrega viene en ISO, ej. "2023-05-30T00:00:00.000+00:00"
    const iso = this.pedido.fecha_entrega.substring(0, 10); // "2023-05-30"
    const [year, mo, day] = iso.split("-");
    this.fechaBase = `${day}/${mo}/${year}`;
    console.log(`Fecha base formateada: ${this.fechaBase}`);
  }
);

When("se solicita planificar multi‑taller", function () {
  const url =
    `http://mrpbackend:8080/planificacion/` +
    `pedido/${this.pedidoId}/multi-taller` +
    `?fechaBase=${encodeURIComponent(this.fechaBase)}`;
  this.response = realizarPeticion("POST", url);
});

Then(
  "la respuesta tendrá statusCode={int} y mensaje={string}",
  function (expectedStatus, expectedMessage) {
    assert.strictEqual(this.response.status, expectedStatus);
    assert.strictEqual(this.response.message, expectedMessage);
  }
);

Then(
  "la cantidad de planificaciones devueltas debe ser mayor que {int}",
  function (n) {
    assert.ok(Array.isArray(this.response.data), "data debe ser array");
    assert.ok(
      this.response.data.length > n,
      `Esperaba >${n}, vinieron ${this.response.data.length}`
    );
  }
);

Then(
  "el pedido con ID debe tener estadoPedido={string} en el sistema",
  function (expectedEstado) {
    const res = realizarPeticion(
      "GET",
      `http://mrpbackend:8080/pedidos/${this.pedidoId}`
    );
    assert.strictEqual(res.status, 200);
    assert.strictEqual(res.data.estadoPedido, expectedEstado);
  }
);
