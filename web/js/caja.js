/*
 * caja.js: validaciones en el NAVEGADOR de los formularios de ventanilla del Cajero
 * (deposito, retiro y transferencia).
 *
 * Que hace:
 *  1) Al salir de un campo de cuenta, consulta /cajero/cuenta y muestra el titular,
 *     el estado y el saldo, para que el cajero confirme que es la cuenta correcta.
 *  2) Al enviar el formulario revisa: monto valido (> 0, maximo 2 decimales),
 *     numeros de cuenta de 10 a 20 digitos, origen distinto de destino,
 *     cuentas ACTIVAS y SALDO SUFICIENTE (retiro y transferencia).
 *  3) Pide una confirmacion antes de enviar y bloquea el boton para evitar doble clic.
 *
 * IMPORTANTE: esto solo mejora la experiencia. El servidor (CajaService) vuelve a
 * validar TODO, porque el JavaScript del navegador se puede saltar.
 *
 * El formulario debe tener id="formCaja", data-operacion y data-ctx (ruta del proyecto).
 */
(function () {
    'use strict';

    // que revisa cada operacion: campos de cuenta, si deben estar activas y si deben tener saldo
    var REGLAS = {
        deposito:      { cuenta:  { saldo: false } },
        retiro:        { cuenta:  { saldo: true } },
        transferencia: { origen:  { saldo: true }, destino: { saldo: false } }
    };
    var ETIQUETAS = { cuenta: 'cuenta', origen: 'cuenta origen', destino: 'cuenta destino' };

    var PATRON_CUENTA = /^[0-9]{10,20}$/;
    var PATRON_MONTO = /^[0-9]+([.,][0-9]{1,2})?$/;
    var MAXIMO_CENTAVOS = 999999999999;   // 9,999,999,999.99 expresado en centavos

    var form = document.getElementById('formCaja');
    if (!form) {
        return;
    }
    var operacion = form.getAttribute('data-operacion');
    var ctx = form.getAttribute('data-ctx') || '';
    var reglas = REGLAS[operacion];
    if (!reglas) {
        return;
    }

    var ids = Object.keys(reglas);
    var cajaErrores = document.getElementById('erroresJs');
    var boton = form.querySelector('button[type="submit"]');
    var textoBoton = boton.textContent;
    var cache = {};   // numero de cuenta -> datos que devolvio el servidor

    function el(id) {
        return document.getElementById(id);
    }

    // ---------- monto ----------

    /** "250.5" -> 25050 (centavos). Devuelve null si el texto no es un monto valido. */
    function aCentavos(texto) {
        var t = (texto || '').trim();
        if (!PATRON_MONTO.test(t)) {
            return null;
        }
        var partes = t.replace(',', '.').split('.');
        var decimales = partes.length > 1 ? (partes[1] + '00').substring(0, 2) : '00';
        return parseInt(partes[0], 10) * 100 + parseInt(decimales, 10);
    }

    function formatear(centavos) {
        return (centavos / 100).toFixed(2);
    }

    // ---------- consulta de cuentas ----------

    function consultar(numero) {
        if (cache[numero]) {
            return Promise.resolve(cache[numero]);
        }
        return fetch(ctx + '/cajero/cuenta?numero=' + encodeURIComponent(numero), {
            credentials: 'same-origin',
            headers: { 'Accept': 'application/json' }
        }).then(function (respuesta) {
            if (!respuesta.ok) {
                throw new Error('HTTP ' + respuesta.status);
            }
            return respuesta.json();
        }).then(function (datos) {
            cache[numero] = datos;
            return datos;
        });
    }

    function mostrarInfo(id, texto, tipo) {
        var span = el('info-' + id);
        if (!span) {
            return;
        }
        span.textContent = texto;
        span.style.color = tipo === 'error' ? '#b3261e' : (tipo === 'ok' ? '#1b7f3b' : '');
    }

    function describir(datos) {
        var texto = 'Titular: ' + datos.titular + ' | ' + datos.tipo + ' | ' + datos.estado
                  + ' | Saldo: $' + datos.saldo;
        return datos.operable ? texto : texto + ' (no puede operar)';
    }

    /** Se ejecuta al salir de un campo de cuenta: muestra los datos de la cuenta. */
    function revisarCampo(id) {
        var numero = el(id).value.trim();
        if (numero === '') {
            mostrarInfo(id, '', '');
            return;
        }
        if (!PATRON_CUENTA.test(numero)) {
            mostrarInfo(id, 'El número de cuenta debe tener entre 10 y 20 dígitos.', 'error');
            return;
        }
        mostrarInfo(id, 'Consultando cuenta...', '');
        consultar(numero).then(function (datos) {
            if (!datos.existe) {
                mostrarInfo(id, datos.mensaje || 'No existe una cuenta con ese número.', 'error');
            } else {
                mostrarInfo(id, describir(datos), datos.operable ? 'ok' : 'error');
            }
        }).catch(function () {
            mostrarInfo(id, 'No se pudo consultar la cuenta; el servidor la validará al enviar.', '');
        });
    }

    // ---------- errores ----------

    function limpiarErrores() {
        cajaErrores.style.display = 'none';
        while (cajaErrores.firstChild) {
            cajaErrores.removeChild(cajaErrores.firstChild);
        }
    }

    function mostrarErrores(lista) {
        limpiarErrores();
        var titulo = document.createElement('strong');
        titulo.textContent = 'Revise lo siguiente:';
        var ul = document.createElement('ul');
        lista.forEach(function (mensaje) {
            var li = document.createElement('li');
            li.textContent = mensaje;   // textContent: nunca interpreta HTML
            ul.appendChild(li);
        });
        cajaErrores.appendChild(titulo);
        cajaErrores.appendChild(ul);
        cajaErrores.style.display = 'block';
        cajaErrores.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }

    function restaurarBoton() {
        boton.disabled = false;
        boton.textContent = textoBoton;
    }

    // ---------- validacion al enviar ----------

    /** Revisa con el servidor que la cuenta exista, este Activa y (si aplica) tenga saldo. */
    function verificarCuenta(id, centavos) {
        var numero = el(id).value.trim();
        var etiqueta = ETIQUETAS[id];
        return consultar(numero).then(function (datos) {
            var errores = [];
            if (!datos.existe) {
                errores.push('No existe la ' + etiqueta + ' ' + numero + '.');
                return errores;
            }
            if (!datos.operable) {
                errores.push('La ' + etiqueta + ' ' + numero + ' está ' + datos.estado
                           + ': solo las cuentas Activas pueden operar.');
            }
            if (reglas[id].saldo && centavos > aCentavos(datos.saldo)) {
                errores.push('Saldo insuficiente en la ' + etiqueta + ' ' + numero
                           + ': disponible $' + datos.saldo + ', solicitado $' + formatear(centavos) + '.');
            }
            return errores;
        }).catch(function () {
            return [];   // si no se pudo consultar, el servidor validara
        });
    }

    function mensajeConfirmacion(centavos) {
        var monto = '$' + formatear(centavos);
        function quien(id) {
            var datos = cache[el(id).value.trim()];
            return el(id).value.trim() + (datos && datos.titular ? ' (' + datos.titular + ')' : '');
        }
        if (operacion === 'deposito') {
            return '¿Confirmar el depósito de ' + monto + ' a la cuenta ' + quien('cuenta') + '?';
        }
        if (operacion === 'retiro') {
            return '¿Confirmar el retiro de ' + monto + ' de la cuenta ' + quien('cuenta') + '?';
        }
        return '¿Confirmar la transferencia de ' + monto + ' de la cuenta ' + quien('origen')
             + ' a la cuenta ' + quien('destino') + '?';
    }

    form.addEventListener('submit', function (evento) {
        evento.preventDefault();
        limpiarErrores();
        var errores = [];

        // 1) monto
        var texto = el('monto').value.trim();
        var centavos = aCentavos(texto);
        if (texto === '') {
            errores.push('Ingrese el monto.');
        } else if (centavos === null) {
            errores.push('El monto debe ser un número con máximo 2 decimales (ejemplo: 250.00).');
        } else if (centavos <= 0) {
            errores.push('El monto debe ser mayor que cero.');
        } else if (centavos > MAXIMO_CENTAVOS) {
            errores.push('El monto excede el máximo permitido por el sistema.');
        }

        // 2) formato de las cuentas
        var cuentasValidas = true;
        ids.forEach(function (id) {
            if (!PATRON_CUENTA.test(el(id).value.trim())) {
                errores.push('La ' + ETIQUETAS[id] + ' debe tener entre 10 y 20 dígitos.');
                cuentasValidas = false;
            }
        });

        // 3) origen distinto de destino
        if (operacion === 'transferencia' && cuentasValidas
                && el('origen').value.trim() === el('destino').value.trim()) {
            errores.push('La cuenta origen y la cuenta destino no pueden ser la misma.');
        }

        if (errores.length > 0) {
            mostrarErrores(errores);
            return;
        }

        // 4) cuentas activas y saldo suficiente (consulta al servidor)
        boton.disabled = true;
        boton.textContent = 'Verificando...';
        Promise.all(ids.map(function (id) {
            return verificarCuenta(id, centavos);
        })).then(function (listas) {
            var problemas = [].concat.apply([], listas);
            if (problemas.length > 0) {
                mostrarErrores(problemas);
                restaurarBoton();
                return;
            }
            if (!window.confirm(mensajeConfirmacion(centavos))) {
                restaurarBoton();
                return;
            }
            boton.textContent = 'Procesando...';
            form.submit();   // submit() no vuelve a disparar este evento
        });
    });

    // al cargar: mostrar datos si el formulario volvio con valores; y al salir de cada campo
    ids.forEach(function (id) {
        el(id).addEventListener('blur', function () {
            revisarCampo(id);
        });
        if (el(id).value.trim() !== '') {
            revisarCampo(id);
        }
    });

    // si el usuario regresa con el boton "atras" del navegador, el boton debe seguir activo
    window.addEventListener('pageshow', restaurarBoton);
})();
