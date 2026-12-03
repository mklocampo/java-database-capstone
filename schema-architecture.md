Esta aplicación de Spring Boot utiliza tanto controladores MVC como REST. 
Se utilizan plantillas de Thymeleaf para los paneles de administración y de doctor, mientras que las API REST sirven a todos los demás módulos. 
La aplicación interactúa con dos bases de datos: MySQL (para datos de pacientes, doctores, citas y administración) y MongoDB (para recetas). 
Todos los controladores dirigen las solicitudes a través de una capa de servicio común, que a su vez delega en los repositorios apropiados. 
MySQL utiliza entidades JPA mientras que MongoDB utiliza modelos de documentos.

1. El usuario accede a las páginas AdminDashboard o Appointment.
2. La acción se dirige al controlador Thymeleaf o REST correspondiente.
3. El controlador invoca la capa de servicio.
4. El servicio consulta al repositorio correspondiente de acuerdo a la solicitud
5. El repositorio accede a la base de datos correspondiente
6. Mediante JPA se mapea la data con las clases
7. Se retorna la información obtenida de la base de datos

<img width="1920" height="1080" alt="java proyecto final" src="https://github.com/user-attachments/assets/5cdce500-dc22-4858-83ab-a0b6b4fd7b85" />
