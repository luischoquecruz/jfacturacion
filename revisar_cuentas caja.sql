--		REVISION DE PEDIDOS Y VENTAS
--select id,tiquete, subtotal,total from pedido order by id desc;
--select id_pedido,sum(subtotal) from venta group by id_pedido order by id_pedido desc;

-- 		REVISION DE AJUSTE DE CUENTAS
--select * from venta where cantidad*precio<>subtotal order by id_pedido desc ,posicion asc;
--select * from pedido_alimento where cantidad*precio<> subtotal order by id_pedido;
--select * from pedido_cuarto where horas*costo<>subtotal order by id_pedido;
--select * from pedido_producto where cantidad*precio<>subtotal order by id_pedido;

---	 	ACTUALIZAR CAMPOS DE LAS CUENTAS QUE VARIAN
--update venta set subtotal=cantidad*precio where cantidad*precio<> subtotal;
--update pedido_alimento set subtotal=cantidad*precio where cantidad*precio<> subtotal;
--update pedido_cuarto set subtotal=horas*costo where horas*costo<>subtotal;
--update pedido_producto set subtotal=cantidad*precio where cantidad*precio<>subtotal 