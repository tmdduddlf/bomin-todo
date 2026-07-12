create sequence FC_RECOMMEND_PLAN_SEQ start with 1 increment by 1 nocache;

create table FC_RECOMMEND_PLAN (
  PLAN_ROW_ID number(19) not null,
  VERSION_NO varchar2(50) not null,
  USE_YN char(1) not null,
  PRODUCT_TYPE varchar2(3) not null,
  GENDER char(1) not null,
  AGE_FROM number(3) not null,
  AGE_TO number(3) not null,
  PAY_TYPE varchar2(10) not null,
  FOCUS_TYPE varchar2(20) not null,
  PLAN_NO number(1) not null,
  PLAN_NAME varchar2(100),
  SORT_NO number(5) not null,
  TREATY_CODE varchar2(50) not null,
  TREATY_NAME varchar2(200),
  JOIN_AMOUNT number(19) not null,
  CREATED_AT timestamp default current_timestamp not null,
  UPDATED_AT timestamp default current_timestamp not null,
  constraint PK_FC_RECOMMEND_PLAN primary key (PLAN_ROW_ID),
  constraint UQ_FC_RECOMMEND_TREATY unique (
    VERSION_NO, PRODUCT_TYPE, GENDER, AGE_FROM, AGE_TO,
    PAY_TYPE, FOCUS_TYPE, PLAN_NO, TREATY_CODE
  ),
  constraint UQ_FC_RECOMMEND_SORT unique (
    VERSION_NO, PRODUCT_TYPE, GENDER, AGE_FROM, AGE_TO,
    PAY_TYPE, FOCUS_TYPE, PLAN_NO, SORT_NO
  ),
  constraint CK_FC_RECOMMEND_AMOUNT check (JOIN_AMOUNT > 0),
  constraint CK_FC_RECOMMEND_PLAN_NO check (PLAN_NO in (1, 2))
);
