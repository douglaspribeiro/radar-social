alter table pdf_exports add column brand_name varchar(180);
alter table pdf_exports add column primary_color varchar(20);
alter table pdf_exports add column include_summary boolean not null default true;
alter table pdf_exports add column include_insights boolean not null default true;
alter table pdf_exports add column include_alerts boolean not null default true;
alter table pdf_exports add column period_start timestamp with time zone;
alter table pdf_exports add column period_end timestamp with time zone;
alter table pdf_exports add column profile_handle varchar(120);
alter table pdf_exports add column content_type varchar(40);
