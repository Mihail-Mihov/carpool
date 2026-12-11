 // Функция за получаване на координати чрез Nominatim API
      async function getCoordinates(city) {
          const response = await fetch(`https://nominatim.openstreetmap.org/search?city=${city}&format=json&addressdetails=1&limit=1`);
          const data = await response.json();

          // Връща координатите на първия резултат
          if (data.length > 0) {
              return [parseFloat(data[0].lat), parseFloat(data[0].lon)];
          } else {
              alert('Не може да се намери координатата за този град.');
              return null;
          }
      }


         // Инициализация на картата
        const map = L.map('map').setView([42.733883, 25.48583], 7);  // Центрирай карта на България

        // Добавяне на карта
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        }).addTo(map);

        // Променлива за съхранение на текущия маршрут и маркерите, за да изтриваме старите при повторно търсене
        let currentRouteControl = null;
        let firstMarker = null;
        let secondMarker = null;

        // Функция за извеждане на маршрута
        document.getElementById('showRoute').addEventListener('click', async function() {
            const fromCity = document.getElementById('fromCity').value;
            const toCity = document.getElementById('toCity').value;

          // Получаваме координатите на градовете
           const fromCoords = await getCoordinates(fromCity);
           const toCoords = await getCoordinates(toCity);

            // Ако координатите не са намерени, не правим нищо
               if (!fromCoords || !toCoords) {
                 return;
              }
              // Ако вече има съществуващ маршрут и маркери ги премахваме от картата
                  if (currentRouteControl) {
                    map.removeControl(currentRouteControl);
                 }
                  if (firstMarker) {
                     map.removeLayer(firstMarker);
                   }
                 if (secondMarker) {
                 map.removeLayer(secondMarker);
               }

               // Добавяне на маркери на картата
               firstMarker = L.marker(fromCoords).addTo(map).bindPopup('От: ' + fromCity);
               secondMarker =  L.marker(toCoords).addTo(map).bindPopup('До: ' + toCity);


            // Чертаене на маршрут между двата града
             currentRouteControl =  L.Routing.control({
                waypoints: [
                    L.latLng(fromCoords),
                    L.latLng(toCoords)
                ],
                routeWhileDragging: true // Позволява да се премества маршрута
            }).addTo(map);
        });


        document.getElementById('deleteRoute').addEventListener('click', async function() {
                deleteRoute();
        });

//        document.getElementById('addTripBtn').addEventListener('click', function() {
//           const fromCity = document.getElementById('fromCity') ? document.getElementById('fromCity').value : "";
//             const toCity = document.getElementById('toCity') ? document.getElementById('toCity').value : "";
//        });



           // Функция за изтриване на маршрута
        async function deleteRoute() {
                     if (!currentRouteControl || !firstMarker || !secondMarker) {
                    alert('Картата е занулена.');
                    return;
                   }
                  if (currentRouteControl) {
                   map.removeControl(currentRouteControl);
                  }
                  if (firstMarker) {
                    map.removeLayer(firstMarker);
                   }
                  if (secondMarker) {
                    map.removeLayer(secondMarker);
                   }
              }

   function closeModal() {
        document.getElementById('modal-container').innerHTML = '';
    }

    function closeNewTripModal(){
        document.getElementById('modal-trip-container').innerHTML = '';
    }


     document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape') {
            closeModal();
        }
    });

    document.body.addEventListener("htmx:afterOnLoad", function(evt) {
        if (evt.detail.xhr.getResponseHeader("HX-Trigger") === "loginSuccess") {
            closeModal();
            location.reload();
        }
    });


function updateFileName() {
    const fileInput = document.getElementById('file-upload');
    const fileNameSpan = document.getElementById('file-name');
    fileNameSpan.textContent = fileInput.files.length > 0
        ? fileInput.files[0].name
        : "";
}

/// За разкриване на полето за паролата при логина
function togglePasswordVisibility() {
    const passwordInput = document.getElementById('password');
    const toggleIcon = document.getElementById('togglePasswordIcon');

    if (passwordInput.type === 'password') {
        passwordInput.type = 'text';
        toggleIcon.classList.remove('fa-eye');
        toggleIcon.classList.add('fa-eye-slash');
    } else {
        passwordInput.type = 'password';
        toggleIcon.classList.remove('fa-eye-slash');
        toggleIcon.classList.add('fa-eye');
    }
}