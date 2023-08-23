// Importante: Asegúrate de tener el id "myChart" en tu elemento canvas.
const ctx = document.getElementById('myChart').getContext('2d');
let myChart;

// Función para actualizar el gráfico con nuevos datos.
function updateChart(data) {
    if (myChart) {
        myChart.destroy(); // Destruir el gráfico existente antes de actualizarlo.
    }

    myChart = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Frecuencia',
                data: data.values,
                backgroundColor: 'rgba(75, 192, 192, 0.2)',
                borderColor: 'rgba(75, 192, 192, 1)',
                borderWidth: 1
            }]
        },
        options: {
            scales: {
                y: {
                    beginAtZero: true
                }
            }
        }
    });
}

// Función para cargar y actualizar los datos desde la base de datos.
function loadData(startDate, endDate) {
    $.ajax({
        url: 'ruta-a-tu-api', // Cambia esto por la URL de tu API.
        method: 'GET',
        data: {
            start: startDate,
            end: endDate
        },
        success: function (response) {
            const data = {
                labels: response.labels,
                values: response.values
            };
            updateChart(data);
        },
        error: function (error) {
            console.error('Error al cargar los datos:', error);
        }
    });
}

// Llama a esta función con el rango de fechas deseado, por ejemplo: loadData('2023-01-01', '2023-02-28');
