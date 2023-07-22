function calcularIMCDefault() {
    var talla = parseFloat(document.getElementById('talla').value);
    var peso = parseFloat(document.getElementById('peso').value);
    var imc = peso / (talla * talla);

  	if (isNaN(talla) || isNaN(peso)) {
    document.getElementById('imc').value = '';
    return;
  }

    var resultadoIMC = imc.toFixed(2); // Redondea el IMC a dos decimales

  document.getElementById('imc').value = resultadoIMC;
  }