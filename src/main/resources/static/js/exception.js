function limitDigits(input, maxLength) {
  if (input.value.length > maxLength) {
    input.value = input.value.slice(0, maxLength);
  }
}

function closeNotification() {
    var notification = document.querySelector('.notification');
    notification.style.display = 'none';
}

function sanitizeInput(inputElement) {
  // Obtén el valor actual del campo de entrada
  let inputValue = inputElement.value;

  // Elimina cualquier carácter no numérico
  inputValue = inputValue.replace(/[^0-9]/g, '');

  // Asegúrate de que no exceda la longitud máxima permitida
  const maxLength = 9;
  if (inputValue.length > maxLength) {
    inputValue = inputValue.slice(0, maxLength);
  }

  // Actualiza el valor del campo de entrada con la versión filtrada
  inputElement.value = inputValue;
}

