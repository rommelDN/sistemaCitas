/* get styles*/
const SUCCESS_CLASS = 'form-control-success';
const ERROR_CLASS = 'form-control-error';

/* inputs */
const password1 = document.getElementById('password1');
const password2 = document.getElementById('password2');
const input_dni = document.getElementById('inputDni');
const input_telefono = document.getElementById('inputTelefono');
const input_email = document.getElementById('inputUsuario');

/* message inputs*/
const message_password = document.getElementById('error-message-password');
const message_dni = document.getElementById('error-message-dni');
const message_tel = document.getElementById('error-message-telefono');
const message_email = document.getElementById('error-message-email');

/* Eventos inputs */
password1.addEventListener('input', validatePasswordMatch);
password2.addEventListener('input', validatePasswordMatch);
input_dni.addEventListener('input',validateDNI);
input_telefono.addEventListener('input',validateTelefono);
input_email.addEventListener('input',validateEmailPattern);

/* FUNCTIONS */
function validateDNI(){
	message_dni.textContent = '';
	input_dni.classList.remove(SUCCESS_CLASS, ERROR_CLASS);
	const dnivalue = input_dni.value;
	if(dnivalue !== ''){
		if(dnivalue.length < 8){
			message_dni.textContent = 'El dni debe tener 8 digitos.';    
			message_dni.style.color = 'red';
			input_dni.classList.add(ERROR_CLASS);
		}else{
			message_dni.textContent = 'El dni es válido';
			message_dni.style.color = '#00a74a';
			input_dni.classList.add(SUCCESS_CLASS);
		}
	}
}

function validateTelefono(){
	message_tel.textContent = '';
	input_telefono.classList.remove(SUCCESS_CLASS, ERROR_CLASS);
	const tel_value = input_telefono.value;
	if(tel_value !== ''){
		if(tel_value.length < 9){
			message_tel.textContent = 'El teléfono debe tener 9 digitos.';
			message_tel.style.color = 'red';
			input_telefono.classList.add(ERROR_CLASS);
		}else{
			message_tel.textContent = 'El teléfono es válido';
			message_tel.style.color = '#00a74a';
			input_telefono.classList.add(SUCCESS_CLASS);
		}
	}
}

function validateEmailPattern(){
	message_email.textContent = '';
	input_email.classList.remove(SUCCESS_CLASS, ERROR_CLASS);
	const email_value = input_email.value;
	const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{3,}$/;
	if(email_value !== ''){
		if (emailPattern.test(email_value)) {
		    message_email.textContent = 'El correo electrónico es válido.';
		    message_email.style.color = '#00a74a';
		    input_email.classList.add(SUCCESS_CLASS)
		} else {
		    message_email.textContent = 'El correo electrónico no es válido.';
		    message_email.style.color = 'red';
		    input_email.classList.add(ERROR_CLASS);
		}
	}
}
		
function validatePasswordMatch() {
	const pass1 = password1.value;
	const pass2 = password2.value;		 
		    
	message_password.textContent = '';
	password1.classList.remove(SUCCESS_CLASS, ERROR_CLASS);
	password2.classList.remove(SUCCESS_CLASS, ERROR_CLASS);
		
	if (pass1 !== '' && pass2 !== '') {
		if(pass1.length > 6 && pass2.length > 6){
			if (pass1 === pass2) {
				message_password.textContent = 'Las contraseñas coinciden.';    
				message_password.style.color = '#00a74a';
				password1.classList.add(SUCCESS_CLASS);
				password2.classList.add(SUCCESS_CLASS);
			} else {
				message_password.textContent = 'Las contraseñas no coinciden.';
				message_password.style.color = 'red';
				password1.classList.add(ERROR_CLASS);
				password2.classList.add(ERROR_CLASS);
			}
		}else{
			message_password.textContent = 'Las contraseña debe tener mas de 6 digitos.';
			message_password.style.color = 'red';
		}
	} 
}