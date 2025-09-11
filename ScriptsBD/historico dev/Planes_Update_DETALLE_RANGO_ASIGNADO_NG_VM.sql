CREATE OR REPLACE FORCE EDITIONABLE VIEW "SNS"."DETALLE_RANGO_ASIGNADO_NG_VM" ("ID_DET_RANG_ASIG_NG", "N_INICIO", "N_FINAL", "ID_TIPO_MODALIDAD", "OFICIO_SOL_ASIG", "FECHA_SOL_ASIG", "IDO_PNN", "IDA_PNN", "ID_INEGI", "NOM_POBLACION", "DESC_REGION", "FECHA_MIGRACION", "ID_NIR_ANTERIOR", "NOM_MUNICIPIO", "NOM_ESTADO", "ID_ABN", "PRESUSCRIPCION", "FECHA_CONSOLIDACION", "CDG_NIR", "ID_SERIE", "NOM_PST", "NOMC_PST", "CDG_PST", "ABC", "COD_TIPO_RED", "DESC_TIPO_RED", "NOM_CEN_ORIGEN", "NOM_CEN_DESTINO", "DESC_ESTATUS_RANGO", "COD_ESTATUS_RANGO", "NUM_OFICIO_SOLICITANTE", "FECHA_SOLICITUD", "OFICIO_RESERVA", "FECHA_RESERVA", "ID_OPERADOR") AS 
SELECT rs.id_rango_serie
    || rs.id_serie
    || rs.id_nir id_det_rang_asig_ng,
    --Se inserta esta cambio para completar a 4 carecteres
    --las n_inicio que tiene 1,2,3 caracteres
    LPAD(rs.n_inicio, 4, '0') n_inicio,
    --Se inserta esta cambio para completar a 4 carecteres
    --las n_inicio que tiene 1,2,3 caracteres
    LPAD(rs.n_final, 4, '0') n_final,
    rs.id_tipo_modalidad,
    rs.oficio_sol_asig, 
    rs.fecha_sol_asig, 
    rs.ido_pnn,
    rs.ida_pnn,
    pob.id_inegi,
    pob.nombre nom_poblacion,
    reg.id_region desc_region,
    pob.fecha_migracion,
    pob.id_nir_anterior,
    mun.nombre nom_municipio,
    --Se cambia el nombre del estado para la abreviatura
    est.abreviatura nom_estado,
    abn.id_abn,
    abn.presuscripcion,
    abn.fecha_consolidacion,
    nir.cdg_nir,
    ser.id_serie,
    pst.nombre nom_pst,
    pst.nombre_corto nomC_Pst,
    pst.cdg_pst,
    pst.abc,
    tred.id_tipo_red cod_tipo_red,
    tred.descripcion desc_tipo_red,
    cen.nombre nom_Cen_Origen,
    cenD.nombre nom_Cen_Destino,
    er.descripcion desc_Estatus_Rango,
    er.id_estatus_rango cod_estatus_rango,
      sol.num_oficio_solicitante, 
    sol.fecha_solicitud,
    res.num_oficio_int oficio_reserva,
    res.fch_oficio fecha_reserva,
    --se agrega para evitar que cuando se creen pst desde el SNS
    --el campo id_operador no salga vacio
    case when pst.ida is null then pst.ido
         when pst.ido is null then pst.ida
         when pst.ido is not null and pst.ida is not null then pst.ida
         else NULL
         end id_operador     
  FROM rango_serie rs
  LEFT JOIN cat_tipo_modalidad tmod
  ON rs.id_tipo_modalidad = tmod.id_tipo_modalidad
  LEFT JOIN cat_central cen
  ON rs.id_central_origen = cen.id_central
  LEFT JOIN cat_central cenD
  ON rs.id_central_destino = cenD.id_central
  LEFT JOIN cat_serie ser
  ON rs.id_serie = ser.id_serie
  AND rs.id_nir  = ser.id_nir
  LEFT JOIN cat_nir nir
  ON ser.id_nir = nir.id_nir
  LEFT JOIN cat_abn abn
  ON nir.id_abn = abn.id_abn
  LEFT JOIN cat_region reg
  ON SUBSTR(nir.cdg_nir, 0, 1) = reg.id_region
  LEFT JOIN cat_poblacion pob
  ON rs.id_poblacion = pob.id_inegi
  LEFT JOIN cat_municipio mun
  ON pob.id_municipio = mun.id_municipio
  AND mun.id_estado   = pob.id_estado
  LEFT JOIN cat_estado est
  ON pob.id_estado  = est.id_estado
  AND mun.id_estado = est.id_estado
  LEFT JOIN cat_tipo_red tred
  ON rs.id_tipo_red = tred.id_tipo_red
  LEFT JOIN cat_estatus_rango er
  ON rs.id_status_rango = er.id_estatus_rango
  LEFT JOIN cat_pst pst
  ON rs.id_pst_asignatario = pst.id_pst
  LEFT JOIN sol_solicitud sol
  ON rs.id_sol = sol.id_sol_solicitud
  LEFT JOIN ng_reserva res
  ON rs.id_sol              = res.id_sol
  WHERE (rs.id_status_rango = 'A')
  OR (rs.id_status_rango    = 'M')
  OR (rs.id_status_rango    = 'O');
  
 
