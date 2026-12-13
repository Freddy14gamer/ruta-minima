# Ruta mínima | Desvíos para repartos

Una calle cerrada cambia el tiempo de entrega de un pedido. Esta herramienta calcula el camino más rápido en una red dirigida y permite excluir vías cerradas sin tocar el archivo original.

## Ejecutar con Java 27 y Maven 3.9

```sh
mvn verify
java -jar target/ruta-minima.jar ejemplo.txt Mercado Colegio Plaza:Colegio
```

## Formato y decisiones

Cada fila en UTF-8 contiene origen, destino y minutos positivos separados por punto y coma. Los dos primeros argumentos tras el archivo son el origen y el destino. Los siguientes, opcionales, son cierres en la forma `origen:destino`. Los nombres distinguen mayúsculas y minúsculas. Para una calle de doble sentido registra dos filas.

Dijkstra con cola de prioridad y reconstrucción de predecesores. El ejemplo toma **11 minutos por Parque** al cerrar Plaza → Colegio. Quita el último argumento para ver el recorrido de 7 minutos. Son tiempos ficticios fijos, sin tráfico en vivo.
