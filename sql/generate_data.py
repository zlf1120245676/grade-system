# -*- coding: utf-8 -*-
"""
大学成绩管理系统 测试数据生成脚本
运行: python generate_data.py
产出: 同目录 data.sql
所有账号默认密码均为 123456（BCrypt 加密存储）。
"""
import random
import os

rng = random.Random(20261231)

# 123456 的 BCrypt 哈希（Spring Security BCryptPasswordEncoder 可校验 $2b$ 前缀）
PWD = "$2b$10$TnP.MDVZ1n2nzVVtzimA3eFzI2Tb6TzV4.JnCUl7n4Q0sNxSwHXF."
SEMESTER = "2026-2027-1"

SURNAMES = list("王李张刘陈杨黄赵吴周徐孙马朱胡郭何高林罗郑梁谢宋唐许韩冯邓曹彭曾肖田董袁潘蒋蔡余杜叶程苏魏吕丁任沈姚卢姜崔钟谭陆汪范金石廖贾夏韦付方白邹孟熊秦邱江尹薛闫段雷侯龙史陶黎贺顾毛郝龚邵万钱严覃武戴莫孔向汤")
GIVEN = ["伟", "芳", "娜", "敏", "静", "丽", "强", "磊", "军", "洋", "勇", "艳", "杰", "娟", "涛", "明", "超", "秀英", "霞", "平", "刚", "桂英", "文轩", "子涵", "雨泽", "欣怡", "梓萱", "浩然", "诗涵", "宇轩", "思远", "嘉怡", "梦琪", "俊杰", "雅婷", "志强", "海燕", "建国", "国华", "晓东"]

def name():
    return rng.choice(SURNAMES) + rng.choice(GIVEN)

def phone():
    return "1" + rng.choice(["38", "39", "35", "36", "58", "88", "77"]) + "".join(str(rng.randint(0, 9)) for _ in range(8))

def esc(s):
    return str(s).replace("'", "''")

def gp_of(score):
    if score >= 90: return 4.0
    if score >= 85: return 3.7
    if score >= 82: return 3.3
    if score >= 78: return 3.0
    if score >= 75: return 2.7
    if score >= 72: return 2.3
    if score >= 68: return 2.0
    if score >= 64: return 1.5
    if score >= 60: return 1.0
    return 0.0

def level_of(score):
    if score >= 90: return "优秀"
    if score >= 80: return "良好"
    if score >= 70: return "中等"
    if score >= 60: return "及格"
    return "不及格"

def clamp(x, lo=0, hi=100):
    return max(lo, min(hi, x))

lines = []
W = lines.append

W("-- =====================================================================")
W("-- 大学成绩管理系统 测试数据（由 generate_data.py 生成，请勿手工修改）")
W("-- 账号: admin / teacher01..teacher12 / 学号, 密码均为 123456")
W("-- =====================================================================")
W("USE grade_db;")
W("SET NAMES utf8mb4;")
W("SET FOREIGN_KEY_CHECKS = 0;")
W("TRUNCATE TABLE enrollment;")
W("TRUNCATE TABLE teaching;")
W("TRUNCATE TABLE course;")
W("TRUNCATE TABLE student;")
W("TRUNCATE TABLE teacher;")
W("TRUNCATE TABLE clazz;")
W("TRUNCATE TABLE major;")
W("TRUNCATE TABLE sys_user;")
W("")

# ---------------- 专业 ----------------
majors = [
    (1, "080901", "计算机科学与技术", "信息工程学院"),
    (2, "080902", "软件工程", "信息工程学院"),
    (3, "080910T", "数据科学与大数据技术", "信息工程学院"),
]
W("INSERT INTO major (id,major_code,major_name,department) VALUES")
W(",\n".join(f"({i},'{c}','{n}','{d}')" for i, c, n, d in majors) + ";")
W("")

# ---------------- 班级 ----------------
short = {1: "计科", 2: "软工", 3: "数科"}
# 各班人数：计科 11+10=21，软工 12+11=23，数科 12+12=24
class_size = {
    1: 11, 2: 10,
    3: 12, 4: 11,
    5: 12, 6: 12,
}
classes = []  # (id, name, grade, major_id)
cid = 0
for mi, _, mname, _ in majors:
    for grade in (2024, 2025):
        cid += 1
        cname = f"{short[mi]}{str(grade)[2:]}01班"
        classes.append((cid, cname, str(grade), mi))
W("INSERT INTO clazz (id,class_name,grade,major_id) VALUES")
W(",\n".join(f"({i},'{n}','{g}',{m})" for i, n, g, m in classes) + ";")
W("")

# ---------------- 教师账号 + 教师信息 ----------------
teacher_names = ["王建国", "李慧敏", "张志强", "刘晓燕", "陈海涛", "杨雪梅",
                 "赵立军", "黄丽娟", "周文斌", "吴雅芳", "徐鹏飞", "孙晓琳"]
titles = ["教授", "副教授", "讲师", "讲师", "副教授", "教授", "讲师", "副教授", "助教", "讲师", "副教授", "讲师"]
W("INSERT INTO sys_user (id,username,password,real_name,role,status) VALUES")
user_rows = [(1, "admin", "系统管理员", "ADMIN")]
for ti in range(1, 13):
    user_rows.append((1 + ti, f"teacher{ti:02d}", teacher_names[ti - 1], "TEACHER"))
W(",\n".join(f"({uid},'{un}','{PWD}','{esc(rn)}','{role}',1)" for uid, un, rn, role in user_rows) + ";")
W("")

W("INSERT INTO teacher (id,user_id,teacher_no,name,gender,title,department,phone) VALUES")
trows = []
for ti in range(1, 13):
    gender = "男" if ti in (1, 3, 5, 7, 9, 11) else "女"
    trows.append(f"({ti},{1+ti},'T{ti:03d}','{teacher_names[ti-1]}','{gender}','{titles[ti-1]}','信息工程学院','{phone()}')")
W(",\n".join(trows) + ";")
W("")

# ---------------- 学生账号 + 学生信息 ----------------
students = []  # (id,user_id,no,name,gender,major,class,year)
sid = 0
user_id = 13
W("INSERT INTO sys_user (id,username,password,real_name,role,status) VALUES")
stu_user_rows = []
for (clid, cname, grade, mi) in classes:
    for seq in range(1, class_size[clid] + 1):
        sid += 1
        user_id += 1
        # 学号: 年级 + 专业码2位 + 班号2位 + 序号2位
        no = f"{grade}{mi:02d}01{seq:02d}"
        sname = name()
        gender = "男" if rng.random() < 0.58 else "女"
        students.append((sid, user_id, no, sname, gender, mi, clid, int(grade)))
        stu_user_rows.append((user_id, no, sname))
W(",\n".join(f"({uid},'{no}','{PWD}','{esc(nm)}','STUDENT',1)" for uid, no, nm in stu_user_rows) + ";")
W("")

W("INSERT INTO student (id,user_id,student_no,name,gender,major_id,class_id,enrollment_year,phone) VALUES")
srows = []
for sid, uid, no, nm, gender, mi, clid, year in students:
    srows.append(f"({sid},{uid},'{no}','{esc(nm)}','{gender}',{mi},{clid},{year},'{phone()}')")
W(",\n".join(srows) + ";")
W("")

# ---------------- 课程 ----------------
courses = [
    ("C001", "高等数学A(上)", 5.0, 80, "必修", None),
    ("C002", "大学英语(三)", 3.0, 48, "必修", None),
    ("C003", "思想道德与法治", 3.0, 48, "必修", None),
    ("C004", "计算机导论", 2.0, 32, "必修", 1),
    ("C005", "C语言程序设计", 4.0, 64, "必修", 1),
    ("C006", "数据结构", 4.0, 64, "必修", 1),
    ("C007", "数据库原理与应用", 3.5, 56, "必修", 1),
    ("C008", "Java面向对象程序设计", 3.5, 56, "必修", 1),
    ("C009", "计算机网络", 3.0, 48, "必修", 1),
    ("C010", "操作系统", 3.5, 56, "必修", 1),
    ("C011", "软件工程导论", 3.0, 48, "必修", 2),
    ("C012", "Web前端开发技术", 3.0, 48, "必修", 2),
    ("C013", "Java Web应用开发", 3.5, 56, "必修", 2),
    ("C014", "软件测试与质量保证", 2.5, 40, "选修", 2),
    ("C015", "人工智能导论", 2.0, 32, "选修", 3),
    ("C016", "大数据技术原理", 3.0, 48, "选修", 3),
]
W("INSERT INTO course (id,course_no,course_name,credit,hours,course_type,major_id) VALUES")
crows = []
for i, (no, nm, credit, hours, ctype, mid) in enumerate(courses, start=1):
    midv = "NULL" if mid is None else str(mid)
    crows.append(f"({i},'{no}','{nm}',{credit},{hours},'{ctype}',{midv})")
W(",\n".join(crows) + ";")
W("")

# ---------------- 开课安排 ----------------
# 2024级(大三)课程 / 2025级(大二)课程
grade_courses = {
    "2024": ["C013", "C007", "C009", "C011"],
    "2025": ["C005", "C006", "C001", "C002"],
}
course_id_by_no = {c[0]: i + 1 for i, c in enumerate(courses)}
schedule_slots = ["周一第1-2节", "周一第3-4节", "周二第1-2节", "周二第5-6节",
                  "周三第3-4节", "周四第1-2节", "周四第7-8节", "周五第3-4节"]
rooms = ["教A-101", "教A-203", "教B-305", "教B-402", "实验楼-机房1", "实验楼-机房3", "教C-201", "教C-308"]

teachings = []  # dict
tid = 0
slot_idx = 0
for (clid, cname, grade, mi) in classes:
    for cno in grade_courses[grade]:
        tid += 1
        teacher_id = ((tid - 1) % 12) + 1
        usual_w = 40 if cno in ("C005", "C013", "C012") else 30
        # 默认已提交；指定两个班的特定课程为“未提交”，便于教师演示录入
        status = 1
        if clid == 1 and cno == "C013":
            teacher_id = 1  # teacher01 王建国 的 Java Web 待录入
            status = 0
        if clid == 4 and cno == "C005":
            status = 0
        teachings.append(dict(id=tid, course=course_id_by_no[cno], teacher=teacher_id,
                              clazz=clid, room=rooms[slot_idx % len(rooms)],
                              schedule=schedule_slots[slot_idx % len(schedule_slots)],
                              cap=60, uw=usual_w, ew=100 - usual_w, status=status,
                              elective=False))
        slot_idx += 1

# 两门跨班公选课（class_id 为 NULL），容量大于已选人数，供学生演示选课
# C014 已公布成绩；C015 处于选课/待录入阶段（score_status=0、成绩为空），供选课退课演示
for cno, teacher_id, cap, estatus in [("C014", 9, 80, 1), ("C015", 6, 80, 0)]:
    tid += 1
    teachings.append(dict(id=tid, course=course_id_by_no[cno], teacher=teacher_id,
                          clazz=None, room="教D-101", schedule="周三第7-8节",
                          cap=cap, uw=30, ew=70, status=estatus, elective=True))

W("INSERT INTO teaching (id,course_id,teacher_id,class_id,semester,classroom,schedule_time,capacity,usual_weight,exam_weight,score_status) VALUES")
trows = []
for t in teachings:
    cl = "NULL" if t["clazz"] is None else str(t["clazz"])
    trows.append(
        f"({t['id']},{t['course']},{t['teacher']},{cl},'{SEMESTER}',"
        f"'{t['room']}','{t['schedule']}',{t['cap']},{t['uw']},{t['ew']},{t['status']})"
    )
W(",\n".join(trows) + ";")
W("")

# ---------------- 选课与成绩 ----------------
# 学生基础能力，保证同一学生成绩有一定相关性
ability = {sid: rng.gauss(78, 9) for sid, *_ in students}

enroll_rows = []
eid = 0

def add_enrollment(t, stu_id, submitted):
    global eid
    eid += 1
    if not submitted:
        enroll_rows.append(
            f"({eid},{t['id']},{stu_id},NULL,NULL,NULL,NULL,NULL,"
            f"'2026-08-30 09:{rng.randint(10,59):02d}:00',NULL)"
        )
        return
    base = ability[stu_id]
    usual = clamp(base + rng.gauss(4, 4))
    exam = clamp(base + rng.gauss(-1, 7))
    # 少量学生发挥失常
    if rng.random() < 0.04:
        exam = clamp(exam - rng.uniform(12, 22))
    total = round(usual * t["uw"] / 100 + exam * t["ew"] / 100, 1)
    gp = gp_of(total)
    lvl = level_of(total)
    day = rng.randint(20, 27)
    enroll_rows.append(
        f"({eid},{t['id']},{stu_id},{usual:.1f},{exam:.1f},{total:.1f},{gp:.1f},'{lvl}',"
        f"'2026-08-30 09:{rng.randint(10,59):02d}:00','2026-12-{day} 15:{rng.randint(10,59):02d}:00')"
    )

stu_by_class = {}
for s in students:
    stu_by_class.setdefault(s[6], []).append(s[0])

for t in teachings:
    if not t["elective"]:
        for sid_ in stu_by_class[t["clazz"]]:
            add_enrollment(t, sid_, t["status"] == 1)
    else:
        # 公选课随机抽取约 22 人；未提交成绩的公选课只写选课记录、成绩为空
        chosen = rng.sample([s[0] for s in students], 22)
        for sid_ in chosen:
            add_enrollment(t, sid_, t["status"] == 1)

W("INSERT INTO enrollment (id,teaching_id,student_id,usual_score,exam_score,total_score,grade_point,grade_level,select_time,score_time) VALUES")
W(",\n".join(enroll_rows) + ";")
W("")
W("SET FOREIGN_KEY_CHECKS = 1;")
W("")
W(f"-- 数据统计: 专业 {len(majors)} 个, 班级 {len(classes)} 个, 教师 12 名, 学生 {len(students)} 名, "
  f"课程 {len(courses)} 门, 开课班 {len(teachings)} 个, 选课成绩记录 {len(enroll_rows)} 条")

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "data.sql")
with open(out, "w", encoding="utf-8") as f:
    f.write("\n".join(lines))
print("generated:", out)
print("students:", len(students), "teachings:", len(teachings), "enrollments:", len(enroll_rows))
