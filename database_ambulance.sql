--
-- PostgreSQL database dump
--

\restrict amFSh3fPcje4piOMD3Q4kE1Dr2vvv6MWf8Z1RZTmTV085sIZwl5QIkzRFTokCBc

-- Dumped from database version 18.3
-- Dumped by pg_dump version 18.3

-- Started on 2026-04-06 19:02:59

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 2 (class 3079 OID 18997)
-- Name: pgcrypto; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA public;


--
-- TOC entry 5140 (class 0 OID 0)
-- Dependencies: 2
-- Name: EXTENSION pgcrypto; Type: COMMENT; Schema: -; Owner: 
--

COMMENT ON EXTENSION pgcrypto IS 'cryptographic functions';


--
-- TOC entry 896 (class 1247 OID 19036)
-- Name: ambulance_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.ambulance_status AS ENUM (
    'available',
    'on_mission',
    'maintenance',
    'out_of_service'
);


ALTER TYPE public.ambulance_status OWNER TO postgres;

--
-- TOC entry 899 (class 1247 OID 19046)
-- Name: mission_status; Type: TYPE; Schema: public; Owner: postgres
--

CREATE TYPE public.mission_status AS ENUM (
    'pending',
    'dispatched',
    'in_progress',
    'completed',
    'cancelled'
);


ALTER TYPE public.mission_status OWNER TO postgres;

--
-- TOC entry 263 (class 1255 OID 19057)
-- Name: set_updated_at(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.set_updated_at() RETURNS trigger
    LANGUAGE plpgsql
    AS $$

BEGIN

    NEW.updated_at = NOW();

    RETURN NEW;

END;

$$;


ALTER FUNCTION public.set_updated_at() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 222 (class 1259 OID 19079)
-- Name: ambulance; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.ambulance (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    registration_number character varying(30) NOT NULL,
    model character varying(100),
    capacity smallint DEFAULT 1 NOT NULL,
    status public.ambulance_status DEFAULT 'available'::public.ambulance_status NOT NULL,
    current_hospital_id bigint,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    current_latitude numeric,
    current_longitude numeric,
    CONSTRAINT ambulance_capacity_check CHECK ((capacity > 0))
);


ALTER TABLE public.ambulance OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 19105)
-- Name: driver; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.driver (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    phone character varying(30) NOT NULL,
    license_number character varying(50) NOT NULL,
    hire_date date,
    ambulance_id uuid,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    password character varying(255)
);


ALTER TABLE public.driver OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 19059)
-- Name: hospital; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.hospital (
    id bigint NOT NULL,
    code character varying(30) NOT NULL,
    name character varying(150) NOT NULL,
    address_line character varying(255),
    city character varying(100) NOT NULL,
    phone character varying(30),
    latitude numeric(9,6),
    longitude numeric(9,6),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    password character varying(255)
);


ALTER TABLE public.hospital OWNER TO postgres;

--
-- TOC entry 220 (class 1259 OID 19058)
-- Name: hospital_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.hospital_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.hospital_id_seq OWNER TO postgres;

--
-- TOC entry 5141 (class 0 OID 0)
-- Dependencies: 220
-- Name: hospital_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.hospital_id_seq OWNED BY public.hospital.id;


--
-- TOC entry 225 (class 1259 OID 19150)
-- Name: mission; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.mission (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    mission_code character varying(40) NOT NULL,
    patient_id uuid NOT NULL,
    ambulance_id uuid NOT NULL,
    origin_hospital_id bigint,
    destination_hospital_id bigint,
    pickup_address character varying(255),
    pickup_latitude numeric(9,6),
    pickup_longitude numeric(9,6),
    scheduled_at timestamp with time zone,
    started_at timestamp with time zone,
    completed_at timestamp with time zone,
    status public.mission_status DEFAULT 'pending'::public.mission_status NOT NULL,
    priority_level smallint DEFAULT 2 NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT mission_check CHECK (((completed_at IS NULL) OR (started_at IS NULL) OR (completed_at >= started_at))),
    CONSTRAINT mission_priority_level_check CHECK (((priority_level >= 1) AND (priority_level <= 3)))
);


ALTER TABLE public.mission OWNER TO postgres;

--
-- TOC entry 224 (class 1259 OID 19133)
-- Name: patient; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.patient (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    first_name character varying(100) NOT NULL,
    last_name character varying(100) NOT NULL,
    birth_date date,
    national_id character varying(50),
    phone character varying(30),
    emergency_contact character varying(100),
    blood_type character varying(5),
    allergies text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    password character varying(255)
);


ALTER TABLE public.patient OWNER TO postgres;

--
-- TOC entry 4917 (class 2604 OID 19062)
-- Name: hospital id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.hospital ALTER COLUMN id SET DEFAULT nextval('public.hospital_id_seq'::regclass);


--
-- TOC entry 5131 (class 0 OID 19079)
-- Dependencies: 222
-- Data for Name: ambulance; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.ambulance (id, registration_number, model, capacity, status, current_hospital_id, is_active, created_at, updated_at, current_latitude, current_longitude) FROM stdin;
4e802cea-fc39-4004-bbfb-a07252f64f8f	AMB-001-SS	Mercedes Sprinter	2	available	1	t	2026-03-27 19:51:05.065528+01	2026-04-03 21:11:27.939574+01	30.3342	-9.3976
28dfe481-57fd-446f-9493-2bf178d7da90	AMB-002-SS	Ford Transit	1	available	2	t	2026-03-27 19:51:05.065528+01	2026-04-03 21:11:27.939574+01	30.3450	-9.4000
\.


--
-- TOC entry 5132 (class 0 OID 19105)
-- Dependencies: 223
-- Data for Name: driver; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.driver (id, first_name, last_name, phone, license_number, hire_date, ambulance_id, is_active, created_at, updated_at, password) FROM stdin;
9bcbfcf3-21a0-4f5e-b007-320fe848e8a6	Youssef	El Idrissi	+212611111111	LIC-MA-0001	2023-04-10	4e802cea-fc39-4004-bbfb-a07252f64f8f	t	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
d7a10f2d-5fc8-4b1b-82b3-c159677b1651	Salma	Alaoui	+212622222222	LIC-MA-0002	2024-01-15	28dfe481-57fd-446f-9493-2bf178d7da90	t	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
\.


--
-- TOC entry 5130 (class 0 OID 19059)
-- Dependencies: 221
-- Data for Name: hospital; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.hospital (id, code, name, address_line, city, phone, latitude, longitude, is_active, created_at, updated_at, password) FROM stdin;
1	HOP-AGD	Hopital Agadir Central	Avenue Hassan II	Agadir	+212600000001	30.427755	-9.598107	t	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
2	HOP-INK	Clinique Inzegane	Boulevard Mohammed V	Inzegane	+212600000002	30.355000	-9.540000	t	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
\.


--
-- TOC entry 5134 (class 0 OID 19150)
-- Dependencies: 225
-- Data for Name: mission; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.mission (id, mission_code, patient_id, ambulance_id, origin_hospital_id, destination_hospital_id, pickup_address, pickup_latitude, pickup_longitude, scheduled_at, started_at, completed_at, status, priority_level, notes, created_at, updated_at) FROM stdin;
c0f19a44-e7ea-4a30-843e-0d3aa5e74c01	MIS-2026-0002	741a789d-e8db-4ae2-a581-00b8a1ff5e8a	4e802cea-fc39-4004-bbfb-a07252f64f8f	2	1	Ait Melloul centre	30.334000	-9.500000	2026-03-27 21:51:05.065528+01	\N	2026-04-01 21:13:44.558603+01	completed	2	Transport programme	2026-03-27 19:51:05.065528+01	2026-04-01 21:13:44.596421+01
494d205b-7d6b-4245-b5ed-a01ecf0bd52c	MIS-2026-0001	4ba65f85-dfbc-44dc-84e0-f50e16c038bd	4e802cea-fc39-4004-bbfb-a07252f64f8f	1	2	Quartier Talborjt, Agadir	30.420000	-9.590000	2026-03-27 20:06:05.065528+01	\N	2026-04-01 21:13:59.374911+01	completed	1	Douleur thoracique	2026-03-27 19:51:05.065528+01	2026-04-01 21:13:59.410444+01
\.


--
-- TOC entry 5133 (class 0 OID 19133)
-- Dependencies: 224
-- Data for Name: patient; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.patient (id, first_name, last_name, birth_date, national_id, phone, emergency_contact, blood_type, allergies, created_at, updated_at, password) FROM stdin;
4ba65f85-dfbc-44dc-84e0-f50e16c038bd	Hicham	Bennani	1990-08-21	CNIE-AB12345	+212633333333	Mere: +212644444444	O+	Aucune	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
741a789d-e8db-4ae2-a581-00b8a1ff5e8a	Imane	Rafik	1985-03-11	CNIE-CD67890	+212655555555	Frere: +212666666666	A-	Penicilline	2026-03-27 19:51:05.065528+01	2026-03-27 19:51:05.065528+01	\N
d2c3c68c-a77d-41e6-aeb9-bfe329f54955	zakaria	yahiaoui	\N	\N	0663656796	\N	\N	\N	2026-04-04 18:28:21.680928+01	2026-04-04 18:28:21.680928+01	qwerty
2db4bc42-3539-4a44-8134-1740c6f262f1	zakaria	yahiaoui	\N	\N	0663656796	\N	\N	\N	2026-04-04 18:29:09.506475+01	2026-04-04 18:29:09.506475+01	qwert
\.


--
-- TOC entry 5142 (class 0 OID 0)
-- Dependencies: 220
-- Name: hospital_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.hospital_id_seq', 2, true);


--
-- TOC entry 4947 (class 2606 OID 19097)
-- Name: ambulance ambulance_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ambulance
    ADD CONSTRAINT ambulance_pkey PRIMARY KEY (id);


--
-- TOC entry 4949 (class 2606 OID 19099)
-- Name: ambulance ambulance_registration_number_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ambulance
    ADD CONSTRAINT ambulance_registration_number_key UNIQUE (registration_number);


--
-- TOC entry 4952 (class 2606 OID 19127)
-- Name: driver driver_ambulance_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.driver
    ADD CONSTRAINT driver_ambulance_id_key UNIQUE (ambulance_id);


--
-- TOC entry 4954 (class 2606 OID 19125)
-- Name: driver driver_license_number_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.driver
    ADD CONSTRAINT driver_license_number_key UNIQUE (license_number);


--
-- TOC entry 4956 (class 2606 OID 19123)
-- Name: driver driver_phone_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.driver
    ADD CONSTRAINT driver_phone_key UNIQUE (phone);


--
-- TOC entry 4958 (class 2606 OID 19121)
-- Name: driver driver_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.driver
    ADD CONSTRAINT driver_pkey PRIMARY KEY (id);


--
-- TOC entry 4943 (class 2606 OID 19078)
-- Name: hospital hospital_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.hospital
    ADD CONSTRAINT hospital_code_key UNIQUE (code);


--
-- TOC entry 4945 (class 2606 OID 19076)
-- Name: hospital hospital_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.hospital
    ADD CONSTRAINT hospital_pkey PRIMARY KEY (id);


--
-- TOC entry 4968 (class 2606 OID 19173)
-- Name: mission mission_mission_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_mission_code_key UNIQUE (mission_code);


--
-- TOC entry 4970 (class 2606 OID 19171)
-- Name: mission mission_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_pkey PRIMARY KEY (id);


--
-- TOC entry 4960 (class 2606 OID 19149)
-- Name: patient patient_national_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.patient
    ADD CONSTRAINT patient_national_id_key UNIQUE (national_id);


--
-- TOC entry 4962 (class 2606 OID 19147)
-- Name: patient patient_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.patient
    ADD CONSTRAINT patient_pkey PRIMARY KEY (id);


--
-- TOC entry 4950 (class 1259 OID 19194)
-- Name: idx_ambulance_status; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_ambulance_status ON public.ambulance USING btree (status);


--
-- TOC entry 4963 (class 1259 OID 19197)
-- Name: idx_mission_ambulance_id; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_mission_ambulance_id ON public.mission USING btree (ambulance_id);


--
-- TOC entry 4964 (class 1259 OID 19196)
-- Name: idx_mission_patient_id; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_mission_patient_id ON public.mission USING btree (patient_id);


--
-- TOC entry 4965 (class 1259 OID 19198)
-- Name: idx_mission_scheduled_at; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_mission_scheduled_at ON public.mission USING btree (scheduled_at);


--
-- TOC entry 4966 (class 1259 OID 19195)
-- Name: idx_mission_status; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_mission_status ON public.mission USING btree (status);


--
-- TOC entry 4978 (class 2620 OID 19200)
-- Name: ambulance trg_ambulance_updated_at; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_ambulance_updated_at BEFORE UPDATE ON public.ambulance FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- TOC entry 4979 (class 2620 OID 19201)
-- Name: driver trg_driver_updated_at; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_driver_updated_at BEFORE UPDATE ON public.driver FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- TOC entry 4977 (class 2620 OID 19199)
-- Name: hospital trg_hospital_updated_at; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_hospital_updated_at BEFORE UPDATE ON public.hospital FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- TOC entry 4981 (class 2620 OID 19203)
-- Name: mission trg_mission_updated_at; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_mission_updated_at BEFORE UPDATE ON public.mission FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- TOC entry 4980 (class 2620 OID 19202)
-- Name: patient trg_patient_updated_at; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER trg_patient_updated_at BEFORE UPDATE ON public.patient FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();


--
-- TOC entry 4971 (class 2606 OID 19100)
-- Name: ambulance ambulance_current_hospital_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ambulance
    ADD CONSTRAINT ambulance_current_hospital_id_fkey FOREIGN KEY (current_hospital_id) REFERENCES public.hospital(id) ON DELETE SET NULL;


--
-- TOC entry 4972 (class 2606 OID 19128)
-- Name: driver driver_ambulance_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.driver
    ADD CONSTRAINT driver_ambulance_id_fkey FOREIGN KEY (ambulance_id) REFERENCES public.ambulance(id) ON DELETE SET NULL;


--
-- TOC entry 4973 (class 2606 OID 19179)
-- Name: mission mission_ambulance_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_ambulance_id_fkey FOREIGN KEY (ambulance_id) REFERENCES public.ambulance(id) ON DELETE RESTRICT;


--
-- TOC entry 4974 (class 2606 OID 19189)
-- Name: mission mission_destination_hospital_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_destination_hospital_id_fkey FOREIGN KEY (destination_hospital_id) REFERENCES public.hospital(id) ON DELETE SET NULL;


--
-- TOC entry 4975 (class 2606 OID 19184)
-- Name: mission mission_origin_hospital_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_origin_hospital_id_fkey FOREIGN KEY (origin_hospital_id) REFERENCES public.hospital(id) ON DELETE SET NULL;


--
-- TOC entry 4976 (class 2606 OID 19174)
-- Name: mission mission_patient_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.mission
    ADD CONSTRAINT mission_patient_id_fkey FOREIGN KEY (patient_id) REFERENCES public.patient(id) ON DELETE RESTRICT;


-- Completed on 2026-04-06 19:02:59

--
-- PostgreSQL database dump complete
--

\unrestrict amFSh3fPcje4piOMD3Q4kE1Dr2vvv6MWf8Z1RZTmTV085sIZwl5QIkzRFTokCBc

