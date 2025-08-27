-- 插入真实的法律场景数据
-- 让虚拟城市真正"活"起来

-- 插入虚拟城市数据
INSERT INTO virtual_cities (id, name, description, total_districts, total_buildings, is_active, created_at, updated_at) VALUES
('city-001', '法治新城', '一个充满法律智慧的现代化城市，每个角落都蕴含着民法典的精神', 8, 50, true, NOW(), NOW());

-- 插入城市区域数据
INSERT INTO city_districts (id, city_id, name, description, district_type, coordinates, created_at, updated_at) VALUES
('district-001', 'city-001', '住宅生活区', '普通市民的日常居住区域，这里发生着最真实的邻里关系和物业纠纷', 'RESIDENTIAL', '{"x": 100, "y": 100, "width": 200, "height": 150}', NOW(), NOW()),
('district-002', 'city-001', '商业贸易区', '繁华的商业中心，合同签订、消费维权的主要场所', 'COMMERCIAL', '{"x": 350, "y": 100, "width": 180, "height": 120}', NOW(), NOW()),
('district-003', 'city-001', '法院司法区', '庄严的司法区域，诉讼程序和法律救济的核心地带', 'JUDICIAL', '{"x": 100, "y": 300, "width": 150, "height": 100}', NOW(), NOW()),
('district-004', 'city-001', '教育文化区', '学校、图书馆聚集地，知识产权和教育法律问题的发源地', 'EDUCATIONAL', '{"x": 300, "y": 280, "width": 160, "height": 130}', NOW(), NOW()),
('district-005', 'city-001', '医疗健康区', '医院和诊所集中区域，医疗纠纷和人身权利保护的重要场所', 'MEDICAL', '{"x": 500, "y": 200, "width": 140, "height": 110}', NOW(), NOW()),
('district-006', 'city-001', '金融服务区', '银行、保险公司聚集地，金融合同和投资纠纷的多发区', 'FINANCIAL', '{"x": 200, "y": 450, "width": 170, "height": 100}', NOW(), NOW()),
('district-007', 'city-001', '交通运输区', '车站、停车场等交通枢纽，交通事故和运输合同纠纷频发', 'TRANSPORTATION', '{"x": 400, "y": 420, "width": 180, "height": 90}', NOW(), NOW()),
('district-008', 'city-001', '休闲娱乐区', '公园、体育场馆，公共场所安全和娱乐合同纠纷的场所', 'ENTERTAINMENT', '{"x": 50, "y": 500, "width": 120, "height": 80}', NOW(), NOW());

-- 插入建筑物数据
INSERT INTO city_buildings (id, district_id, name, description, building_type, coordinates, scenario_triggers, created_at, updated_at) VALUES
-- 住宅区建筑
('building-001', 'district-001', '阳光小区', '典型的住宅小区，经常发生邻里纠纷、物业管理问题', 'RESIDENTIAL_COMPLEX', '{"x": 120, "y": 120}', '["neighbor_dispute", "property_management"]', NOW(), NOW()),
('building-002', 'district-001', '和谐家园', '高档住宅区，涉及业主权利、装修纠纷等问题', 'RESIDENTIAL_COMPLEX', '{"x": 180, "y": 140}', '["owner_rights", "renovation_dispute"]', NOW(), NOW()),
('building-003', 'district-001', '民法公寓', '出租公寓楼，租赁合同纠纷的高发地', 'APARTMENT', '{"x": 250, "y": 160}', '["rental_contract", "tenant_rights"]', NOW(), NOW()),

-- 商业区建筑
('building-004', 'district-002', '诚信商场', '大型购物中心，消费者权益保护的重要场所', 'SHOPPING_MALL', '{"x": 380, "y": 130}', '["consumer_rights", "product_quality"]', NOW(), NOW()),
('building-005', 'district-002', '合同大厦', '写字楼，各种商业合同签订和纠纷处理', 'OFFICE_BUILDING', '{"x": 450, "y": 150}', '["business_contract", "company_dispute"]', NOW(), NOW()),
('building-006', 'district-002', '市场广场', '传统市场，买卖合同和食品安全问题', 'MARKET', '{"x": 400, "y": 180}', '["sales_contract", "food_safety"]', NOW(), NOW()),

-- 司法区建筑
('building-007', 'district-003', '人民法院', '审理各类民事纠纷的庄严殿堂', 'COURTHOUSE', '{"x": 150, "y": 330}', '["civil_litigation", "court_procedure"]', NOW(), NOW()),
('building-008', 'district-003', '法律援助中心', '为困难群众提供法律帮助', 'LEGAL_AID_CENTER', '{"x": 200, "y": 350}', '["legal_aid", "rights_protection"]', NOW(), NOW()),
('building-009', 'district-003', '公证处', '办理各种公证业务', 'NOTARY_OFFICE', '{"x": 120, "y": 370}', '["notarization", "document_authentication"]', NOW(), NOW()),

-- 教育区建筑
('building-010', 'district-004', '知识产权大学', '培养法律人才的高等学府', 'UNIVERSITY', '{"x": 350, "y": 320}', '["intellectual_property", "education_contract"]', NOW(), NOW()),
('building-011', 'district-004', '民法图书馆', '收藏丰富法律资料的知识宝库', 'LIBRARY', '{"x": 400, "y": 350}', '["copyright", "information_access"]', NOW(), NOW()),

-- 医疗区建筑
('building-012', 'district-005', '仁爱医院', '综合性医院，医疗纠纷和患者权利保护', 'HOSPITAL', '{"x": 530, "y": 230}', '["medical_malpractice", "patient_rights"]', NOW(), NOW()),
('building-013', 'district-005', '健康诊所', '社区诊所，基础医疗服务纠纷', 'CLINIC', '{"x": 570, "y": 260}', '["medical_service", "health_contract"]', NOW(), NOW()),

-- 金融区建筑
('building-014', 'district-006', '民生银行', '提供各种金融服务的银行', 'BANK', '{"x": 250, "y": 480}', '["loan_contract", "financial_dispute"]', NOW(), NOW()),
('building-015', 'district-006', '保险公司', '各种保险业务和理赔纠纷', 'INSURANCE_COMPANY', '{"x": 300, "y": 500}', '["insurance_contract", "claim_dispute"]', NOW(), NOW()),

-- 交通区建筑
('building-016', 'district-007', '中央车站', '交通枢纽，运输合同和旅客权利', 'TRAIN_STATION', '{"x": 450, "y": 450}', '["transport_contract", "passenger_rights"]', NOW(), NOW()),
('building-017', 'district-007', '停车场', '机动车停放，停车合同纠纷', 'PARKING_LOT', '{"x": 500, "y": 470}', '["parking_contract", "vehicle_damage"]', NOW(), NOW()),

-- 娱乐区建筑
('building-018', 'district-008', '法治公园', '市民休闲娱乐的公共场所', 'PARK', '{"x": 80, "y": 530}', '["public_safety", "recreational_activity"]', NOW(), NOW()),
('building-019', 'district-008', '体育馆', '体育活动和赛事举办地', 'SPORTS_CENTER', '{"x": 120, "y": 550}', '["sports_contract", "event_liability"]', NOW(), NOW());

-- 插入场景数据
INSERT INTO scenarios (id, code, title, description, category, difficulty_level, estimated_duration, initial_context, learning_objectives, created_at, updated_at) VALUES
-- 邻里纠纷场景
('scenario-001', 'NEIGHBOR_001', '楼上漏水风波', '楼上邻居装修导致漏水，损坏了您的天花板和家具。如何通过法律途径维护自己的权益？', 'NEIGHBOR_RELATIONS', 'BEGINNER', 15, 
'{"location": "阳光小区", "characters": ["业主张三", "楼上邻居李四", "物业经理"], "situation": "装修漏水造成财产损失"}',
'["学习相邻关系的法律规定", "掌握财产损害赔偿原则", "了解物业管理责任"]', NOW(), NOW()),

('scenario-002', 'NEIGHBOR_002', '噪音扰民困扰', '隔壁邻居深夜装修，严重影响您的休息。多次沟通无果，该如何解决？', 'NEIGHBOR_RELATIONS', 'BEGINNER', 12,
'{"location": "和谐家园", "characters": ["受害业主", "噪音制造者", "物业管理员"], "situation": "深夜装修噪音扰民"}',
'["理解环境权的法律保护", "学习噪音污染的法律后果", "掌握维权途径"]', NOW(), NOW()),

-- 消费者权益场景
('scenario-003', 'CONSUMER_001', '网购商品质量问题', '在网上购买的手机存在质量问题，商家拒绝退换货。作为消费者，您有哪些权利？', 'CONSUMER_RIGHTS', 'BEGINNER', 18,
'{"location": "诚信商场", "characters": ["消费者王五", "商家客服", "平台客服"], "situation": "网购商品质量问题退货纠纷"}',
'["学习消费者权益保护法", "掌握网购七天无理由退货", "了解平台责任"]', NOW(), NOW()),

('scenario-004', 'CONSUMER_002', '预付卡消费陷阱', '办理了健身房年卡，但健身房突然关门，预付费用无法退回。如何维权？', 'CONSUMER_RIGHTS', 'INTERMEDIATE', 25,
'{"location": "体育馆", "characters": ["消费者", "健身房老板", "其他受害消费者"], "situation": "预付费消费商家跑路"}',
'["理解预付费消费的法律风险", "学习集体维权的方式", "掌握合同解除的条件"]', NOW(), NOW()),

-- 合同纠纷场景
('scenario-005', 'CONTRACT_001', '房屋租赁纠纷', '租房合同到期，房东要求涨租金，否则不续租。合同中没有约定涨租条款，怎么办？', 'CONTRACT_DISPUTES', 'INTERMEDIATE', 20,
'{"location": "民法公寓", "characters": ["租客", "房东", "中介"], "situation": "租房合同续租涨价纠纷"}',
'["学习房屋租赁合同的法律规定", "理解合同变更的条件", "掌握租赁权益保护"]', NOW(), NOW()),

('scenario-006', 'CONTRACT_002', '装修合同违约', '与装修公司签订合同后，对方使用劣质材料且延期交工。如何追究违约责任？', 'CONTRACT_DISPUTES', 'INTERMEDIATE', 30,
'{"location": "合同大厦", "characters": ["业主", "装修公司负责人", "监理"], "situation": "装修合同违约纠纷"}',
'["学习合同违约责任", "掌握损害赔偿计算", "了解合同解除条件"]', NOW(), NOW()),

-- 婚姻家庭场景
('scenario-007', 'FAMILY_001', '离婚财产分割', '夫妻感情破裂准备离婚，对于房产、存款等财产分割存在争议。法律如何规定？', 'MARRIAGE_FAMILY', 'ADVANCED', 35,
'{"location": "人民法院", "characters": ["丈夫", "妻子", "法官", "律师"], "situation": "离婚财产分割纠纷"}',
'["学习夫妻财产制度", "掌握离婚财产分割原则", "了解子女抚养权规定"]', NOW(), NOW()),

('scenario-008', 'FAMILY_002', '赡养老人义务', '父母年迈需要赡养，兄弟姐妹之间对赡养责任分担有争议。法律如何规定赡养义务？', 'MARRIAGE_FAMILY', 'INTERMEDIATE', 25,
'{"location": "法律援助中心", "characters": ["老人", "子女们", "调解员"], "situation": "赡养义务分担纠纷"}',
'["学习赡养义务的法律规定", "理解家庭责任分担", "掌握老年人权益保护"]', NOW(), NOW()),

-- 侵权责任场景
('scenario-009', 'TORT_001', '交通事故责任', '在十字路口发生交通事故，双方对责任认定有争议。如何确定赔偿责任？', 'TORT_LIABILITY', 'INTERMEDIATE', 28,
'{"location": "中央车站", "characters": ["司机甲", "司机乙", "交警", "保险公司"], "situation": "交通事故责任认定纠纷"}',
'["学习交通事故责任认定", "掌握侵权损害赔偿", "了解保险理赔程序"]', NOW(), NOW()),

('scenario-010', 'TORT_002', '高空抛物伤人', '小区内发生高空抛物伤人事件，无法确定具体责任人。受害者如何获得赔偿？', 'TORT_LIABILITY', 'ADVANCED', 32,
'{"location": "阳光小区", "characters": ["受害者", "楼栋业主", "物业", "保险公司"], "situation": "高空抛物侵权责任纠纷"}',
'["学习高空抛物责任规定", "理解举证责任分配", "掌握集体责任承担"]', NOW(), NOW());

-- 插入场景选择数据
INSERT INTO scenario_choices (id, scenario_id, choice_text, choice_order, legal_basis, consequence_description, score_impact, next_scenario_id, created_at, updated_at) VALUES
-- 楼上漏水风波的选择
('choice-001', 'scenario-001', '直接找楼上邻居理论，要求立即赔偿', 1, '虽然有权要求赔偿，但方式过于激进可能激化矛盾', '邻居态度强硬，拒绝承认责任，矛盾升级', -10, NULL, NOW(), NOW()),
('choice-002', 'scenario-001', '先拍照取证，然后找物业协调处理', 2, '民法典第288条：不动产权利人应当为相邻权利人提供便利', '物业介入调解，邻居同意承担部分责任', 20, NULL, NOW(), NOW()),
('choice-003', 'scenario-001', '直接报警或起诉到法院', 3, '可以通过法律途径解决，但成本较高', '程序复杂，时间较长，但能获得法律保护', 15, NULL, NOW(), NOW()),
('choice-004', 'scenario-001', '忍气吞声，自己承担损失', 4, '放弃合法权益，不符合法律精神', '损失无法挽回，助长不当行为', -20, NULL, NOW(), NOW()),

-- 噪音扰民困扰的选择
('choice-005', 'scenario-002', '深夜敲门理论，要求停止装修', 1, '有权要求停止侵害，但时间和方式不当', '可能引发更大冲突，问题未根本解决', -5, NULL, NOW(), NOW()),
('choice-006', 'scenario-002', '向物业投诉，要求制止违规装修', 2, '民法典第294条：不得违反法律法规以及管理规约', '物业发出整改通知，邻居配合调整装修时间', 25, NULL, NOW(), NOW()),
('choice-007', 'scenario-002', '向环保部门或城管举报', 3, '噪音污染属于环境侵权，可向相关部门举报', '部门介入处理，邻居被要求规范装修时间', 20, NULL, NOW(), NOW()),
('choice-008', 'scenario-002', '购买耳塞，默默忍受', 4, '虽然避免冲突，但放弃了合法权益', '问题持续存在，身心健康受到影响', -15, NULL, NOW(), NOW()),

-- 网购商品质量问题的选择
('choice-009', 'scenario-003', '直接给商家差评，在网上曝光', 1, '有表达意见的权利，但不是最有效的维权方式', '商家可能妥协，但也可能采取报复措施', 5, NULL, NOW(), NOW()),
('choice-010', 'scenario-003', '根据消费者权益保护法要求退货', 2, '消费者权益保护法第24条：七天无理由退货', '商家按法律规定同意退货，维权成功', 30, NULL, NOW(), NOW()),
('choice-011', 'scenario-003', '向平台客服投诉，申请介入', 3, '电商平台有义务保护消费者权益', '平台介入调解，最终获得满意解决', 25, NULL, NOW(), NOW()),
('choice-012', 'scenario-003', '认倒霉，继续使用有问题的商品', 4, '放弃合法权益，助长不良商家行为', '经济损失无法挽回，商家继续欺骗其他消费者', -25, NULL, NOW(), NOW());

-- 插入选择结果数据
INSERT INTO choice_results (id, choice_id, result_type, legal_analysis, learning_points, score_change, next_actions, created_at, updated_at) VALUES
-- 楼上漏水风波结果
('result-001', 'choice-001', 'NEGATIVE', '直接冲突虽然表达了不满，但容易激化矛盾，不利于问题解决。民法典强调和谐邻里关系。', '["学会理性维权", "避免情绪化处理", "寻求合适的解决途径"]', -10, '["寻求物业调解", "准备相关证据", "了解法律途径"]', NOW(), NOW()),
('result-002', 'choice-002', 'POSITIVE', '正确的做法！先取证再协调体现了理性维权。民法典第288条规定了相邻关系的处理原则。', '["取证的重要性", "物业调解的作用", "相邻关系法律规定"]', 20, '["继续协商赔偿金额", "签订赔偿协议", "预防类似问题"]', NOW(), NOW()),
('result-003', 'choice-003', 'NEUTRAL', '法律途径是最后保障，但应先尝试协商。直接诉讼成本较高，时间较长。', '["诉讼的利弊分析", "协商优于诉讼", "法律程序了解"]', 15, '["准备诉讼材料", "寻求法律援助", "评估诉讼成本"]', NOW(), NOW()),
('result-004', 'choice-004', 'NEGATIVE', '忍气吞声是最不可取的做法，既损害了自己的合法权益，也助长了不当行为。', '["维权意识的重要性", "合法权益不容侵犯", "沉默不是解决之道"]', -20, '["重新评估损失", "寻求专业建议", "学习维权知识"]', NOW(), NOW()),

-- 噪音扰民困扰结果
('result-005', 'choice-005', 'NEGATIVE', '深夜理论虽然及时，但方式不当，可能激化矛盾。应选择合适的时间和方式沟通。', '["沟通时机的选择", "理性表达诉求", "避免冲突升级"]', -5, '["白天再次沟通", "寻求第三方调解", "了解相关法规"]', NOW(), NOW()),
('result-006', 'choice-006', 'POSITIVE', '通过物业投诉是正确选择！物业有义务维护小区秩序，制止违规装修行为。', '["物业管理职责", "装修时间规定", "业主权益保护"]', 25, '["监督整改执行", "建立长效机制", "加强邻里沟通"]', NOW(), NOW()),
('result-007', 'choice-007', 'POSITIVE', '向相关部门举报是合法途径，噪音污染确实属于环境侵权范畴。', '["环境权的保护", "政府部门职责", "举报程序了解"]', 20, '["配合部门调查", "提供相关证据", "关注处理结果"]', NOW(), NOW()),
('result-008', 'choice-008', 'NEGATIVE', '消极忍受不仅损害健康，还放弃了合法权益。每个人都有安静生活的权利。', '["环境权的重要性", "健康权不容侵犯", "积极维权的必要性"]', -15, '["重新审视问题", "寻求解决方案", "学习相关法律"]', NOW(), NOW());

-- 更新场景数据，添加更多详细信息
UPDATE scenarios SET 
    initial_context = JSON_SET(initial_context, '$.background_story', '这是一个发生在现代都市中的真实法律问题，需要运用民法典的相关规定来妥善解决。'),
    initial_context = JSON_SET(initial_context, '$.legal_framework', '主要涉及民法典物权编、侵权责任编的相关条文'),
    initial_context = JSON_SET(initial_context, '$.difficulty_tips', '建议先了解相关法条，再结合具体情况分析')
WHERE id IN ('scenario-001', 'scenario-002', 'scenario-003');

-- 插入用户位置示例数据（用于测试）
INSERT INTO user_locations (id, user_id, city_id, district_id, building_id, coordinates, status, last_activity, created_at, updated_at) VALUES
('location-001', 'user-001', 'city-001', 'district-001', 'building-001', '{"x": 120, "y": 120}', 'ACTIVE', NOW(), NOW(), NOW()),
('location-002', 'user-002', 'city-001', 'district-002', 'building-004', '{"x": 380, "y": 130}', 'ACTIVE', NOW(), NOW(), NOW());

COMMIT;