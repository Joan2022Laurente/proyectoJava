import random
from datetime import datetime, timedelta

def date_str(offset):
    if offset == 0:
        return 'CURRENT_DATE'
    elif offset < 0:
        return f'CURRENT_DATE - {-offset}'
    else:
        return f'CURRENT_DATE + {offset}'

sql = []
sql.append('-- Usuarios (1 Admin, 10 Doctores, 10 Pacientes)')
sql.append('INSERT INTO usuario (id_usuario, nombre, apellido, correo, contraseña, rol, fecha_registro, estado) VALUES')

users = []
# Admin
users.append("(1, 'Admin', 'Principal', 'admin@posta.pe', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', CURRENT_DATE, 'ACTIVO')")
# Doctors
for i in range(1, 11):
    users.append(f"({i+1}, 'Doctor{i}', 'Apellido{i}', 'doctor{i}@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'MEDICO', CURRENT_DATE - 30, 'ACTIVO')")
# Patients
for i in range(1, 11):
    users.append(f"({i+11}, 'Paciente{i}', 'Perez{i}', 'paciente{i}@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'PACIENTE', CURRENT_DATE - 30, 'ACTIVO')")

sql.append(',\n'.join(users) + ';')
sql.append('')

sql.append('-- Administradores')
sql.append("INSERT INTO administrador (id_admin, id_usuario, cargo) VALUES (1, 1, 'Director de Sistemas');")
sql.append('')

sql.append('-- Colegiaturas')
sql.append('INSERT INTO colegiatura (id_colegiatura, codigo_colegiatura, fecha_emision, estado) VALUES')
colegiaturas = []
for i in range(1, 11):
    colegiaturas.append(f"({i}, 'CMP{10000+i}', CURRENT_DATE - 300, 'VIGENTE')")
sql.append(',\n'.join(colegiaturas) + ';')
sql.append('')

sql.append('-- Médicos (2 por especialidad)')
sql.append('INSERT INTO medico (id_medico, id_usuario, id_servicio, id_colegiatura, telefono, estado) VALUES')
medicos = []
for i in range(1, 11):
    servicio = ((i-1) // 2) + 1
    medicos.append(f"({i}, {i+1}, {servicio}, {i}, '999888{i:03d}', 'ACTIVO')")
sql.append(',\n'.join(medicos) + ';')
sql.append('')

sql.append('-- Pacientes')
sql.append('INSERT INTO paciente (id_paciente, id_usuario, dni, telefono, direccion, fecha_nacimiento, sexo) VALUES')
pacientes = []
for i in range(1, 11):
    sexo = 'MASCULINO' if i%2==0 else 'FEMENINO'
    pacientes.append(f"({i}, {i+11}, '4567{i:04d}', '987654{i:03d}', 'Av. Principal {i}', '1990-01-{i:02d}', '{sexo}')")
sql.append(',\n'.join(pacientes) + ';')
sql.append('')

# Generate 50 appointments
sql.append('-- Horarios y Citas para Estadísticas')
horarios = []
citas = []
estado_cita = ['ATENDIDA', 'CANCELADA', 'REPROGRAMADA', 'CONFIRMADA']

id_horario = 1
id_cita = 1

random.seed(42)

for day_offset in range(-28, 5):  # from 28 days ago to 4 days in future
    # 2 appointments per day
    for _ in range(2):
        medico_id = random.randint(1, 10)
        paciente_id = random.randint(1, 10)
        
        hora = f"{random.randint(8,12):02d}:{random.choice(['00', '30'])}"
        hora_fin = f"{int(hora[:2])}:{(int(hora[3:])+30)%60:02d}"
        if hora_fin.endswith('00'):
            hora_fin = f"{int(hora[:2])+1:02d}:00"
            
        disponibilidad = 'OCUPADO'
        estado = random.choice(estado_cita)
        
        if day_offset > 0:
            estado = random.choice(['CONFIRMADA', 'REPROGRAMADA'])
        elif estado == 'CONFIRMADA':
            estado = 'ATENDIDA' # Past confirmed appointments are attended
            
        if estado == 'CANCELADA':
            disponibilidad = 'LIBRE'

        fecha = date_str(day_offset)
        fecha_registro = f"({fecha} - INTERVAL '{random.randint(0, 5)} days') + TIME '0{random.randint(8,9)}:{random.randint(10,59)}:00'"
        
        horarios.append(f"({id_horario}, {medico_id}, {fecha}, '{hora}', '{hora_fin}', '{disponibilidad}')")
        citas.append(f"({id_cita}, {paciente_id}, {medico_id}, {id_horario}, 'PRESENCIAL', '{estado}', 'Motivo de consulta', {fecha_registro})")
        
        id_horario += 1
        id_cita += 1

# Some empty schedules just in case
for i in range(1, 11):
    horarios.append(f"({id_horario}, {i}, CURRENT_DATE + 1, '15:00', '15:30', 'LIBRE')")
    id_horario += 1

sql.append('INSERT INTO horario (id_horario, id_medico, fecha, hora_inicio, hora_fin, disponibilidad) VALUES')
sql.append(',\n'.join(horarios) + ';')
sql.append('')

sql.append('INSERT INTO cita (id_cita, id_paciente, id_medico, id_horario, modalidad, estado, motivo, fecha_registro) VALUES')
sql.append(',\n'.join(citas) + ';')
sql.append('')

with open('mock_data.sql', 'w', encoding='utf-8') as f:
    f.write('\n'.join(sql))
