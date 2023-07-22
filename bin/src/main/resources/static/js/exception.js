function limitDigits(input, maxLength) {
  if (input.value.length > maxLength) {
    input.value = input.value.slice(0, maxLength);
  }
}

function closeNotification() {
    var notification = document.querySelector('.notification');
    notification.style.display = 'none';
}
