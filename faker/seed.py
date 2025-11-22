#!/usr/bin/env python3
import os, glob, shutil, time
from faker import Faker
import psycopg2
from psycopg2.extras import execute_values

BASE = os.path.dirname(os.path.dirname(__file__))
LOCAL = os.path.join(BASE, 'local_audio_src')
TARGET = os.path.join(BASE, '..', 'devops', 'local_audio')

os.makedirs(TARGET, exist_ok=True)

# copy mp3 files from local_audio_src to devops/local_audio
for f in glob.glob(os.path.join(LOCAL, '*.mp3')):
    shutil.copy(f, TARGET)
    print('copied', f)

# Wait for Postgres to be available if running via docker-compose
print('Seeding users into Postgres...')
time.sleep(2)
conn = psycopg2.connect(dbname='streaming', user='streaming', password='streaming', host='localhost', port=5432)
cur = conn.cursor()
fake = Faker()
users = []
for i in range(10):
    phone = '+380' + fake.msisdn()[:9]
    email = fake.email()
    password_hash = '$2a$10$' + fake.password()[:22]  # placeholder bcrypt-like string
    users.append((phone, email, password_hash))
execute_values(cur, "INSERT INTO users (phone, email, password_hash) VALUES %s ON CONFLICT DO NOTHING", users)
conn.commit()
cur.close()
conn.close()
print('Done.')
