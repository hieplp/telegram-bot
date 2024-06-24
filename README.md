[//]: # (# Telegram Bot)

#### Features:

- [ ] Manage the list of telegram bots.
    - [ ] Manage the list of telegram games.
        - [ ] Blum:
        - [ ] Time Farm:
        - [ ] CEX.IO:
        - [ ] CEDEX:
    - [ ] Create game config.
    - [ ] Get game config list.
    - [ ] Get game config.
    - [ ] Update game config.
- [ ] Manage the list of telegram users.
- [ ] Authentication.

#### Database:

- Config:
    - config_id: varchar(255) primary key
    - name: varchar(255)
    - description: varchar(255)
    - api: varchar(255)
- ConfigParams:
    - config_id: varchar(255) foreign key + primary key
    - name: varchar(255) primary key
- ConfigKeys:
    - key: varchar(255) primary key
    - description: varchar(255)
