DECLARE

	CURSOR C_LIBERACIONES IS
	SELECT ID_SOL_SOLICITUD
	FROM NNG_SOLICITUD_LIBERACION;

BEGIN

    FOR i IN C_LIBERACIONES LOOP

	    DECLARE
		    CURSOR C_NUMERACIONES_LIBERACION IS
	    	SELECT NUM_INICIO, NUM_FINAL 
	    	FROM NNG_LIBERACION_SOLICITADA
	    	WHERE ID_SOL_SOLICITUD = i.ID_SOL_SOLICITUD;
	    	
	    	contadorEspecificas NUMBER;
	    	contadorBloque NUMBER;
    	BEGIN
	    	
	    	contadorEspecificas := 0;
	    	contadorBloque := 0;
	    	
	   		FOR j IN C_NUMERACIONES_LIBERACION LOOP
		    	
		    	IF(j.NUM_INICIO = j.NUM_FINAL)
		    	THEN
		    		contadorEspecificas := contadorEspecificas+1;
		    	END IF;
		    
		    	IF(j.NUM_INICIO != j.NUM_FINAL)
		    	THEN
		    		contadorBloque := contadorBloque+1;
		    	END IF;
	    		
	    	END LOOP;
	    
	    	IF (contadorEspecificas > 0 AND contadorBloque > 0)
	    	THEN
	    		UPDATE NNG_SOLICITUD_LIBERACION
	    		SET TIPO_NUMERACION  = 'A'
	    		WHERE ID_SOL_SOLICITUD = i.ID_SOL_SOLICITUD;
	    		
	    		DBMS_OUTPUT.PUT_LINE('AMBAS');
	    	END IF;
	    	
	    	IF (contadorEspecificas > 0 AND contadorBloque = 0)
	    	THEN
	    		UPDATE NNG_SOLICITUD_LIBERACION
	    		SET TIPO_NUMERACION  = 'E'
	    		WHERE ID_SOL_SOLICITUD = i.ID_SOL_SOLICITUD;

	    		DBMS_OUTPUT.PUT_LINE('ESPECIFICA');
	    	END IF;
	    
	    	IF (contadorEspecificas = 0 AND contadorBloque > 0)
	    	THEN
	    		UPDATE NNG_SOLICITUD_LIBERACION
	    		SET TIPO_NUMERACION  = 'B'
	    		WHERE ID_SOL_SOLICITUD = i.ID_SOL_SOLICITUD;
	    	
	    		DBMS_OUTPUT.PUT_LINE('BLOQUE');
	    	END IF;
	    
	    	IF (contadorEspecificas = 0 AND contadorBloque = 0)
	    	THEN
	    		UPDATE NNG_SOLICITUD_CESION
	    		SET TIPO_NUMERACION  = 'N'
	    		WHERE ID_SOL_SOLICITUD = i.ID_SOL_SOLICITUD;
	    	
	    		DBMS_OUTPUT.PUT_LINE('NO TIENE NUMERACIONES');
	    	END IF;

	   	END;

    END LOOP;

END;


