function hiddenOption() {
    const options = document.querySelectorAll('.hidden-option');
    options.forEach(function(option) {
      option.style.display = 'none';
      option.style.visibility = 'hidden';
    });
}

function actualizarEnlace() {
		var selectElement = document.getElementById("doctorSelect");
		var selectedOption = selectElement.options[selectElement.selectedIndex];
		var idDoctor = selectedOption.value;
		var btnScheduleElement = document.getElementById("btnSchedule");
		btnScheduleElement.setAttribute("href", "/healthylife/paciente/horario/" + idDoctor);
}

function hiddenOptionEspecialidad() {
  const select = document.getElementById('doctorSelect');
  const input = document.getElementById('fechaInput');
  const btn = document.getElementById('btnGenerate');
  const btn2 = document.getElementById('btnSchedule');

  if (input !== null && btn !== null) {

    input.removeAttribute('disabled');
    input.classList.remove('d-none');

    btn.removeAttribute('disabled');
    btn.classList.remove('d-none');

  }

  select.removeAttribute('disabled');
  select.classList.remove('d-none');

  btn2.classList.remove('disabled');

}

$(document).ready(function() {
    var columnsVisible = false;    
    var columnsVisibleOrder = false;

    $('#filter-button').click(function() {
        if (!columnsVisible) {
        $('.filter-column').addClass('show');
        columnsVisible = true;
        } else {
        $('.filter-column').removeClass('show');
        columnsVisible = false;
        }
    });    

    $('#filter-button-order').click(function() {
        if (!columnsVisibleOrder) {
        $('.filter-column-order').addClass('show');
        columnsVisibleOrder = true;
        } else {
        $('.filter-column-order').removeClass('show');
        columnsVisibleOrder = false;
        }
    });    

});