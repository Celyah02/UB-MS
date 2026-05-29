create table if not exists template_item_audit_logs (
    id bigserial primary key,
    item_id bigint not null,
    action varchar(20) not null,
    old_title varchar(120),
    new_title varchar(120),
    changed_at timestamp with time zone not null default now()
);

create or replace function audit_template_item_changes()
returns trigger
language plpgsql
as $$
begin
    if tg_op = 'INSERT' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (new.id, 'CREATED', null, new.title);
        return new;
    end if;

    if tg_op = 'UPDATE' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (new.id, 'UPDATED', old.title, new.title);
        return new;
    end if;

    if tg_op = 'DELETE' then
        insert into template_item_audit_logs (item_id, action, old_title, new_title)
        values (old.id, 'DELETED', old.title, null);
        return old;
    end if;

    return null;
end;
$$;

drop trigger if exists trg_template_item_audit on template_items;

create trigger trg_template_item_audit
after insert or update or delete on template_items
for each row
execute function audit_template_item_changes();
