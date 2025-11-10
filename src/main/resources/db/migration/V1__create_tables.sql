--
-- Name: roles; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.roles (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    name character varying(10) constraint uk_roles_unique_name unique
);

--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.users (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    avatar text,
    birth_date date,
    blocked_at timestamp without time zone,
    email character varying(100) NOT NULL constraint uk_users_unique_email unique ,
    email_activated_at timestamp without time zone,
    gender character varying(6) NOT NULL,
    gsm character varying(13),
    gsm_activated_at timestamp without time zone,
    last_name character varying(50) NOT NULL,
    name character varying(50) NOT NULL,
    password character varying(255) NOT NULL,
    title character varying(50)
);

--
-- Name: user_roles; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.user_roles (
    role_id character varying(255) NOT NULL constraint fk_user_roles_role_id references public.roles(id),
    user_id character varying(255) NOT NULL constraint fk_user_roles_user_id references public.users(id),
    constraint uk_user_roles_unique_user_id_role_id unique (user_id, role_id)
);

--
-- Name: cities; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.cities (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    code character varying(3) NOT NULL constraint uk_cities_unique_code unique,
    name character varying(50) NOT NULL constraint uk_cities_unique_name unique
);

--
-- Name: districts; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.districts (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    name character varying(50) NOT NULL,
    city_id character varying(255) NOT NULL constraint fk_district_city_city_id references public.cities(id) on delete cascade,
    constraint uk_districts_unique_name unique (city_id, name)
);

--
-- Name: addresses; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.addresses (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    address text NOT NULL,
    name character varying(50) NOT NULL,
    city_id character varying(255) NOT NULL constraint fk_address_city_city_id references public.cities(id) on delete cascade ,
    district_id character varying(255) NOT NULL constraint fk_address_district_district_id references public.districts(id) on delete cascade ,
    user_id character varying(255) NOT NULL constraint fk_address_user_user_id references public.users(id) on delete cascade
);

--
-- Name: categories; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.categories (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    content text,
    description text,
    is_active boolean NOT NULL,
    name character varying(50) NOT NULL constraint uk_categories_unique_name unique ,
    slug character varying(255) NOT NULL constraint uk_categories_unique_slug unique ,
    sort bigint NOT NULL
);

--
-- Name: companies; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.companies (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    address text NOT NULL,
    description text,
    name character varying(100) NOT NULL,
    status character varying(12) NOT NULL,
    tax_number character varying(25) NOT NULL,
    tax_office character varying(50) NOT NULL,
    city_id character varying(255) constraint fk_company_city_city_id references public.cities(id),
    district_id character varying(255) constraint fk_company_district_district_id references public.districts(id)
);

--
-- Name: company_categories; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.company_categories (
    category_id character varying(255) NOT NULL constraint fk_company_category_category_id references public.categories(id),
    company_id character varying(255) NOT NULL constraint fk_company_category_company_id references public.companies,
    constraint uk_company_categories_unique_company_id_category_id unique (company_id, category_id)
);


--
-- Name: demands; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.demands (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    begin_date timestamp without time zone NOT NULL,
    content text,
    end_date timestamp without time zone NOT NULL,
    status character varying(25) NOT NULL,
    status_message text,
    title character varying(255) NOT NULL,
    address_id character varying(255) NOT NULL constraint fk_demand_address_address_id references public.addresses(id) on delete cascade,
    category_id character varying(255) NOT NULL constraint fk_demand_category_category_id references public.categories(id) on delete cascade,
    user_id character varying(255) NOT NULL constraint fk_demand_user_user_id references public.users(id) on delete cascade
);

--
-- Name: email_activation_tokens; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.email_activation_tokens (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    expiration_date timestamp without time zone NOT NULL,
    token character varying(64) NOT NULL constraint uk_email_activation_tokens_token unique ,
    user_id character varying(255) NOT NULL constraint fk_email_activation_tokens_user_user_id references public.users(id) on delete cascade
);

--
-- Name: employees; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.employees (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    is_owner boolean NOT NULL,
    company_id character varying(255) NOT NULL constraint fk_employee_user_company_id references public.companies(id) on delete cascade ,
    user_id character varying(255) NOT NULL constraint fk_employee_user_user_id references public.users(id) on delete cascade,
    constraint uk_employees_unique_user_company_id unique (user_id, company_id, is_owner)
);

--
-- Name: gsm_activation_tokens; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.gsm_activation_tokens (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    expiration_date timestamp without time zone NOT NULL,
    token character varying(6) NOT NULL,
    user_id character varying(255) NOT NULL constraint fk_gsm_activation_token_user_user_id references public.users(id) on delete cascade
);

--
-- Name: locations; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.locations (
    id character varying(255) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    description text,
    is_active boolean NOT NULL,
    name character varying(50) NOT NULL,
    city_id character varying(255) NOT NULL constraint fk_location_city_city_id references public.cities(id) on delete cascade ,
    company_id character varying(255) NOT NULL constraint fk_location_company_company_id references public.companies(id) on delete cascade ,
    district_id character varying(255) NOT NULL constraint fk_location_district_district_id references public.districts(id) on delete cascade
);
ALTER TABLE ONLY public.locations ADD CONSTRAINT locations_pkey PRIMARY KEY (id);

--
-- Name: location_categories; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.location_categories (
    category_id character varying(255) NOT NULL constraint fk_location_category_category_id references public.categories(id),
    location_id character varying(255) NOT NULL constraint fk_location_category_location_id references public.locations(id),
    constraint uk_location_categories_unique_location_id_category_id unique (location_id, category_id)
);

--
-- Name: notifications; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.notifications (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    content text NOT NULL,
    content_id character varying(255),
    status character varying(12) NOT NULL,
    type character varying(12) NOT NULL,
    url character varying(255),
    user_id character varying(255) NOT NULL constraint fk_notification_user_user_id references public.users(id) on delete cascade
);

--
-- Name: offers; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.offers (
    id character varying(255) NOT NULL primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    cancel_at timestamp without time zone,
    cancel_message character varying(255),
    price numeric(10,2) NOT NULL,
    status character varying(12) NOT NULL,
    transaction_at timestamp without time zone,
    company_id character varying(255) NOT NULL constraint fk_offer_company_company_id references public.companies(id) on delete cascade ,
    demand_id character varying(255) NOT NULL constraint fk_offer_demand_demand_id references public.demands(id) on delete cascade ,
    employee_id    varchar(255) constraint fk_offer_employee_employee_id references public.employees(id) on delete cascade,
    updated_by_id character varying(255) constraint fk_offer_user_updated_by_id references public.users(id) on delete cascade
);

--
-- Name: offer_conversations; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.offer_conversations (
    id character varying(255) NOT NULL constraint offer_conversations_pkey primary key ,
    created_at timestamp without time zone NOT NULL,
    updated_at timestamp without time zone,
    message text NOT NULL,
    status character varying(12) NOT NULL,
    offer_id character varying(255) NOT NULL constraint fk_offer_conversations_offer_offer_id references public.offers(id) on delete cascade ,
    sender_id character varying(255) NOT NULL constraint fk_offer_conversations_user_sender_id references public.users(id) on delete cascade
);

--
-- Name: offer_updates; Type: TABLE; Schema: public; Owner: postgres
--
create table public.offer_updates (
    offer_id      varchar(255) not null constraint "fk_offer_updates" references public.offers(id) on delete cascade,
    updates varchar(255) not null
);

--
-- Name: messages; Type: TABLE; Schema: public; Owner: postgres
--
CREATE TABLE public.messages (
     id character varying(255) NOT NULL primary key,
     created_at timestamp without time zone NOT NULL,
     updated_at timestamp without time zone,
     user_from_id character varying(255) NOT NULL,
     user_to_id character varying(255) NOT NULL,
     type character varying(12) NOT NULL,
     content text NOT NULL,
     constraint fk_user_message_user_from_id foreign key (user_from_id) references public.users(id) on delete cascade,
     constraint fk_user_message_user_to_id foreign key (user_to_id) references public.users(id) on delete cascade
);