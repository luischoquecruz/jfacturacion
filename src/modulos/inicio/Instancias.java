/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package modulos.inicio;

import impuestos.Servicios_Impuestos;
import javax.swing.SwingWorker;
import modelo.clases.Usuario;
import modelo.control.AlimentoCocinaJpaController;
import modelo.control.CasilleroJpaController;
import modelo.control.ClienteJpaController;
import modelo.control.CuartoPrivadoJpaController;
import modelo.control.CursoJpaController;
import modelo.control.MensualidadJpaController;
import modelo.control.PedidoJpaController;
import modelo.control.ProductoJpaController;
import modelo.control.PromocionJpaController;
import modelo.control.RecaudacionJpaController;
import modelo.control.RolJpaController;
import modelo.control.UsuarioJpaController;
import modelo.control.FacturaJpaController;
import modelo.control.impuestos.EmpresaJpaController;
import modelo.control.impuestos.ParametrosJpaController;
import modulos.acceso.JF_Acceso;
import modulos.alarma.JD_Alerta_Cuarto;
import modulos.caja.JD_Recaudacion;
import modulos.caja.JP_Caja;
import modulos.clientes.JP_Lista_Clientes;
import modulos.cursos.JP_Lista_cursos;
import modulos.facturacion.admin.JD_EditarParam;
import modulos.facturacion.admin.JP_Parametros;
import modulos.facturacion.cliente.JP_Facturacion;
import modulos.informes.JP_Informes;

import modulos.pedidos.JP_Productos_Venta;
import modulos.productos.JP_Lista_Alimentos;
import modulos.productos.JP_Lista_Casilleros;
import modulos.productos.JP_Lista_Cuartos;
import modulos.productos.JP_Lista_Productos;
import modulos.usuarios.JP_Lista_Usuarios;

//import modulos.informes.Reportes;
import recursos.Util;

/**
 *
 * @author Lui
 */
public final class Instancias {

    public static JF_Acceso login;
    public static JFPrincipal padre;
    public static Usuario usuario;
    public static JP_Lista_Usuarios jp_usuarios;
    public static JP_Lista_Productos jp_productos;
    public static JP_Lista_Cuartos jp_cuartos;
    public static JP_Lista_Alimentos jp_alimentos;
    public static JP_Lista_Casilleros jp_casilleros;
    public static JP_Productos_Venta jp_ventas;
    public static JP_Caja jp_caja;
    public static JP_Lista_Clientes jp_clientes;
    public static JP_Informes jp_informes;
    public static JP_Lista_cursos jp_cursos;
    public static JD_Recaudacion jf_recaudaciones;
    public static JD_Alerta_Cuarto jd_alerta;
    public static JD_EditarParam jd_editar_param;
    public static JP_Parametros jp_parametros;
    public static JP_Facturacion jp_facturacion;

    final int LISTA_USUARIOS = 1;
    final int LISTA_PRODUCTOS = 2;
    final int PRINCIPAL = 3;
    final int LOGIN = 4;
    final int CONEXION = 5;
    final int CAJA = 6;
    final int LISTA_CUARTOS = 7;
    final int LISTA_INSUMOS = 8;
    final int LISTA_ALIMENTOS = 9;
    final int LISTA_CASILLEROS = 10;
    final int VENTAS = 11;
    final int LISTA_CLIENTES = 12;
    final int INFORMES = 13;
    final int CURSOS = 14;
    final int RECAUDACIONES = 15;
    final int LISTA_PARAMETROS=16;
    final int FACTURACION=17;

    final public static int TOTAL_OBJETOS = 3;//13 modificar este valor si se agrega otro componente mas al formulario principal

    private static int CONTADOR = 0;
    protected Inicio ini;

    public static ProductoJpaController productos_db;
    public static PedidoJpaController pedidos_db;
    public static UsuarioJpaController usuarios_db;
    public static ClienteJpaController clientes_db;
    public static CuartoPrivadoJpaController cuartos_db;
    public static AlimentoCocinaJpaController alimentos_db;
    public static CasilleroJpaController casilleros_db;
    public static PromocionJpaController promociones_db;
    public static CursoJpaController cursos_db;
    public static RolJpaController rol_db;
    public static RecaudacionJpaController recaudaciones_db;
    public static MensualidadJpaController mensualidad_db;
    //----------------
    public static ParametrosJpaController parametros_db;
    public static EmpresaJpaController empresa_db;
    public static FacturaJpaController factura_db;
    public static Servicios_Impuestos servicios_sin;

    public Instancias(Inicio ini) {
        this.ini = ini;
        iniciar_crear_instancias();
    }

    public void iniciar_crear_instancias() {
        new Crear_Instancia().start();
    }

    public void crear_objeto(final int componente) {
        SwingWorker t = new SwingWorker() {
            @Override
            protected Object doInBackground() throws Exception {
                try {
                    //Thread.sleep(1900);
                    switch (componente) {
                        case CONEXION:
                            ini.set_porcentaje("Conexión con la base de datos");
                            Main.crear_Unidad_Pesistencia();
                            CONTADOR++;

                            break;
                        case PRINCIPAL:
                            padre = new JFPrincipal();
                            if (padre == null) {
                                crear_objeto(PRINCIPAL);
                            }
                            ini.set_porcentaje("Instancia principal");
                            CONTADOR++;

                            break;
                        case LOGIN:

                            login = new JF_Acceso();
                            if (login == null) {
                                crear_objeto(LOGIN);
                            }
                            ini.set_porcentaje("Módulo de acceso al sistema");
                            CONTADOR++;

                            break;
                        case LISTA_USUARIOS:

                            jp_usuarios = new JP_Lista_Usuarios();
                            if (jp_usuarios == null) {
                                crear_objeto(LISTA_USUARIOS);
                            }
                            ini.set_porcentaje("Módulo Administración de usuarios");
                            CONTADOR++;

                            break;
                        case LISTA_PRODUCTOS:

                            jp_productos = new JP_Lista_Productos();
                            if (jp_productos == null) {
                                crear_objeto(LISTA_PRODUCTOS);
                            }
                            jp_productos.cargar_categorias(false);
                            ini.set_porcentaje("Módulo Administración de productos");
                            CONTADOR++;

                            break;
                        case LISTA_CUARTOS:
                            jp_cuartos = new JP_Lista_Cuartos();
                            if (jp_cuartos == null) {
                                crear_objeto(LISTA_CUARTOS);
                            }
                            ini.set_porcentaje("Módulo Administración de cuartos privados");
                            CONTADOR++;

                            break;
                        case LISTA_ALIMENTOS:

                            jp_alimentos = new JP_Lista_Alimentos();
                            if (jp_alimentos == null) {
                                crear_objeto(LISTA_ALIMENTOS);
                            }
                            ini.set_porcentaje("Módulo Administración de alimentos preparados");
                            jp_alimentos.cargar_categorias(false);

                            CONTADOR++;

                            break;
                        case LISTA_CASILLEROS:
                            jp_casilleros = new JP_Lista_Casilleros();
                            if (jp_casilleros == null) {
                                crear_objeto(LISTA_CASILLEROS);
                            }
                            ini.set_porcentaje("Módulo Administración de casilleros");
                            jp_casilleros.Refrescar();

                            CONTADOR++;

                            break;
                        case VENTAS:
                            jp_ventas = new JP_Productos_Venta();
                            if (jp_ventas == null) {
                                crear_objeto(VENTAS);
                            }

                            ini.set_porcentaje("Módulo Administración de ventas");
                            jp_ventas.mostrar_categoria();
                            CONTADOR++;

                            break;
                        case CAJA:
                            jp_caja = new JP_Caja();
                            if (jp_caja == null) {
                                crear_objeto(CAJA);
                            }
                            ini.set_porcentaje("Módulo Administración de cajas");
                            CONTADOR++;

                            break;
                        case LISTA_CLIENTES:
                            jp_clientes = new JP_Lista_Clientes();
                            if (jp_clientes == null) {
                                crear_objeto(LISTA_CLIENTES);
                            }

                            ini.set_porcentaje("Módulo Administración de clientes");
                            CONTADOR++;

                            break;
                        case INFORMES:
                            jp_informes = new JP_Informes();
                            if (jp_informes == null) {
                                crear_objeto(INFORMES);
                            }
                            ini.set_porcentaje("Módulo Gestión de informes");
                            CONTADOR++;

                            break;
                        case CURSOS:
                            jp_cursos = new JP_Lista_cursos();
                            if (jp_cursos == null) {
                                crear_objeto(CURSOS);
                            }
                            ini.set_porcentaje("Módulo administración de cursos");
                            CONTADOR++;

                            break;
                        case RECAUDACIONES:
                            jf_recaudaciones = new JD_Recaudacion();
                            ini.set_porcentaje("Módulo administración de Recaudaciones");
                            break;

                    }

                } catch (Exception e) {
                    Util.error(e, "Error al crear los objetos..." + e.toString());
                    System.exit(0);
//                    CONTADOR++;
                }

                return null;
            }
        };
        t.execute();
    }

    public static boolean finalizado() {
        Util.log("total objetos creados:" + CONTADOR + " / " + TOTAL_OBJETOS);
        return CONTADOR >= TOTAL_OBJETOS;
    }

    public class crear_componente extends Thread {

        protected int componente;

        public crear_componente(final int componente) {
            this.componente = componente;
        }

        @Override
        public void run() {
            try {
                Util.log("Crear componente " + componente);
                switch (componente) {
                    case CONEXION:
                        ini.set_porcentaje("Conexión con la base de datos");
                        Main.crear_Unidad_Pesistencia();
                        CONTADOR++;
                        break;
                    case PRINCIPAL:
                        padre = new JFPrincipal();
                        ini.set_porcentaje("Instancia principal");
                        CONTADOR++;
                        break;
                    case LOGIN:
                        login = new JF_Acceso();
                        ini.set_porcentaje("Módulo de acceso al sistema");
                        CONTADOR++;
                        break;
                    case LISTA_USUARIOS:
                        jp_usuarios = new JP_Lista_Usuarios();
                        ini.set_porcentaje("Módulo Administración de usuarios");
                        CONTADOR++;
                        break;
                    case LISTA_PRODUCTOS:
                        jp_productos = new JP_Lista_Productos();
                        jp_productos.cargar_categorias(false);
                        ini.set_porcentaje("Módulo Administración de productos");
                        CONTADOR++;
                        break;
                    case LISTA_CUARTOS:
                        jp_cuartos = new JP_Lista_Cuartos();
                        ini.set_porcentaje("Módulo Administración de cuartos privados");
                        CONTADOR++;
                        break;
                    case LISTA_ALIMENTOS:
                        jp_alimentos = new JP_Lista_Alimentos();
                        ini.set_porcentaje("Módulo Administración de alimentos preparados");
                        jp_alimentos.cargar_categorias(false);
                        CONTADOR++;
                        break;
                    case LISTA_CASILLEROS:
                        jp_casilleros = new JP_Lista_Casilleros();
                        ini.set_porcentaje("Módulo Administración de casilleros");
                        jp_casilleros.Refrescar();
                        CONTADOR++;
                        break;
                    case VENTAS:
                        jp_ventas = new JP_Productos_Venta();
                        ini.set_porcentaje("Módulo Administración de ventas");
                        jp_ventas.mostrar_categoria();
                        CONTADOR++;
                        break;
                    case CAJA:
                        jp_caja = new JP_Caja();
                        ini.set_porcentaje("Módulo Administración de cajas");
                        CONTADOR++;
                        break;
                    case LISTA_CLIENTES:
                        jp_clientes = new JP_Lista_Clientes();
                        ini.set_porcentaje("Módulo Administración de clientes");
                        CONTADOR++;
                        break;
                    case INFORMES:
                        jp_informes = new JP_Informes();
                        ini.set_porcentaje("Módulo Gestión de informes");
                        CONTADOR++;
                        break;
                    case CURSOS:
                        jp_cursos = new JP_Lista_cursos();
                        ini.set_porcentaje("Módulo administración de cursos");
                        CONTADOR++;
                        break;
                    case RECAUDACIONES:
                        jf_recaudaciones = new JD_Recaudacion();
                        ini.set_porcentaje("Módulo administración de recaudaciones");

                        break;
                    case LISTA_PARAMETROS:
                        jp_parametros=new JP_Parametros();
                        ini.set_porcentaje("Módulo gestión de parámetros SIN");
                        break;
                    case FACTURACION:
                        jp_facturacion=new JP_Facturacion();
                        ini.set_porcentaje("Módulo emisión de facturas");

                }
                Util.error(" componente " + componente + " creado " + CONTADOR);
            } catch (Exception e) {
                Util.error(e, "Error al crar componente " + componente + "..." + e.toString());
                System.exit(0);
            }
        }

    }

    //este clase trabaja perfecto mejor que swingworker
    public class Crear_Instancia extends Thread {

        @Override
        public void run() {
            try {
                Util.error("Conexion bd");
                ini.set_porcentaje("Estableciendo enlace con la base de datos");
                if (!Main.crear_Unidad_Pesistencia()) {
                    ini.set_porcentaje("Error al crear la unidad de pesistencia con la base de datos");
                    Thread.sleep(2000);
                    System.exit(0);
                }
                ini.set_porcentaje("Conexión establecida con la base de datos");
                CONTADOR++;
                ini.set_porcentaje("Creando controladores");
                iniciar_controladores();

                ini.set_porcentaje("Creando módulo principal");
                //creando los componentes gráficos del sistema
                padre = new JFPrincipal();
                ini.set_porcentaje("Instanciando entorno gráfico");
                CONTADOR++;

                new crear_componente(LOGIN).start();
//                new crear_componente(LISTA_USUARIOS).start();
//                new crear_componente(LISTA_PRODUCTOS).start();
//
//                new crear_componente(LISTA_CUARTOS).start();
//                new crear_componente(LISTA_ALIMENTOS).start();
//                new crear_componente(LISTA_CASILLEROS).start();
                new crear_componente(CAJA).start();
//                new crear_componente(VENTAS).start();
//                new crear_componente(LISTA_CLIENTES).start();
//                new crear_componente(INFORMES).start();
//                new crear_componente(CURSOS).start();
//                new crear_componente(RECAUDACIONES).start();
                new crear_componente(LISTA_PARAMETROS).start();
                new crear_componente(FACTURACION).start();
                jd_alerta=new JD_Alerta_Cuarto();

            } catch (InterruptedException e) {
                Util.error(e, "Error al crar las instancias..." + e.toString());
                System.exit(0);
            }
        }

    }

    void iniciar_controladores() {
        try {
            productos_db = new ProductoJpaController(Main.emf);
            pedidos_db = new PedidoJpaController(Main.emf);
            usuarios_db = new UsuarioJpaController(Main.emf);
            clientes_db = new ClienteJpaController(Main.emf);
            cuartos_db = new CuartoPrivadoJpaController(Main.emf);
            alimentos_db = new AlimentoCocinaJpaController(Main.emf);
            casilleros_db = new CasilleroJpaController(Main.emf);
            promociones_db = new PromocionJpaController(Main.emf);
            cursos_db = new CursoJpaController(Main.emf);
            rol_db = new RolJpaController(Main.emf);
            recaudaciones_db = new RecaudacionJpaController(Main.emf);
            mensualidad_db=new MensualidadJpaController(Main.emf);
            parametros_db=new ParametrosJpaController(Main.emf);
            empresa_db=new EmpresaJpaController(Main.emf);
            factura_db=new FacturaJpaController(Main.emf);
            servicios_sin=new Servicios_Impuestos();
            Util.error("15 controladores creados");
        } catch (Exception e) {
            Util.error(e, "Error al crear instancias de controladores BD");
        }
    }

}
