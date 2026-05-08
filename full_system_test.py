import requests
import json
import time

BASE_URL = "http://localhost:8081/api"

def print_result(name, success, message=""):
    status = "PASS" if success else "FAIL"
    print(f"[{status}] {name}: {message}")

def test_full_system():
    print("Starting Full System Test...")

    # 1. Init Admin
    try:
        resp = requests.post(f"{BASE_URL}/auth/init-admin")
        if resp.status_code == 200:
            data = resp.json()
            if data.get('code') == 200:
                print_result("Init Admin", True, data.get('message'))
            else:
                print_result("Init Admin", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
        else:
            print_result("Init Admin", False, f"Status: {resp.status_code}, Text: {resp.text}")
    except Exception as e:
        print_result("Init Admin", False, str(e))

    # 2. Login as Admin
    admin_token = ""
    try:
        payload = {"username": "admin", "password": "admin123"}
        resp = requests.post(f"{BASE_URL}/auth/login", json=payload)
        if resp.status_code == 200:
            data = resp.json()
            if data.get('code') == 200:
                admin_token = data['data']['token']
                print_result("Admin Login", True)
            else:
                print_result("Admin Login", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
                return
        else:
            print_result("Admin Login", False, f"Status: {resp.status_code}, Text: {resp.text}")
            return
    except Exception as e:
        print_result("Admin Login", False, str(e))
        return

    admin_headers = {"Authorization": f"Bearer {admin_token}"}

    # 3. Admin: Check Phone Number Pool (should be accessible)
    try:
        resp = requests.get(f"{BASE_URL}/pool/list", headers=admin_headers)
        if resp.status_code == 200 and resp.json().get('code') == 200:
            print_result("Admin Access Pool", True)
        else:
            print_result("Admin Access Pool", False, resp.text)
    except Exception as e:
        print_result("Admin Access Pool", False, str(e))

    # 4. Login as Employee (user1)
    user_token = ""
    user_id = 0
    try:
        payload = {"username": "user1", "password": "123456"}
        resp = requests.post(f"{BASE_URL}/auth/login", json=payload)
        if resp.status_code == 200 and resp.json().get('code') == 200:
            user_token = resp.json()['data']['token']
            user_id = resp.json()['data']['userId']
            print_result("Employee Login", True)
        else:
            print_result("Employee Login", False, resp.text)
            return
    except Exception as e:
        print_result("Employee Login", False, str(e))
        return

    user_headers = {"Authorization": f"Bearer {user_token}"}

    # 5. Employee: Open Card
    # First, get a number from pool or add one if empty (Admin adds)
    phone_number = f"13800000{int(time.time()) % 1000}" # Unique number
    try:
        # Admin adds number
        payload = {"phoneNumber": phone_number, "operator": "CMCC", "status": "AVAILABLE"}
        add_resp = requests.post(f"{BASE_URL}/pool/add", json=payload, headers=admin_headers)
        if add_resp.status_code != 200 or add_resp.json().get('code') != 200:
             # It might already exist, which is fine, but let's print if it's an error other than "exists"
             msg = add_resp.json().get('message', '')
             if "已存在" not in msg:
                 print_result("Admin Add Number", False, f"Failed: {msg}")

        # Employee opens card
        payload = {
            "phoneNumber": phone_number,
            "packageId": 1,
            "realName": "TestUser",
            "idCard": "110101199001011234"
        }
        resp = requests.post(f"{BASE_URL}/phone-card/open", json=payload, headers=user_headers)
        if resp.status_code == 200:
             data = resp.json()
             if data.get('code') == 200:
                 # Check for new success message
                 if "成功开通" in data.get('message', ''):
                    print_result("Employee Open Card", True, data.get('message'))
                 else:
                    print_result("Employee Open Card", True, f"Success but message differs: {data.get('message')}")
             else:
                 print_result("Employee Open Card", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
        else:
             print_result("Employee Open Card", False, f"Status: {resp.status_code}, Text: {resp.text}")
    except Exception as e:
        print_result("Employee Open Card", False, str(e))

    # 6. Employee: Check Phone Card List
    phone_card_id = 0
    try:
        resp = requests.get(f"{BASE_URL}/phone-card/list", headers=user_headers)
        data = resp.json().get('data', [])
        found = False
        for card in data:
            if card['phoneNumber'] == phone_number:
                found = True
                phone_card_id = card['id']
                # Check data correctness
                if card['realName'] == "TestUser" and card['idCard'] == "110101199001011234":
                    print_result("Employee List Data Correctness", True)
                else:
                    print_result("Employee List Data Correctness", False, f"Expected TestUser/110101199001011234, got {card.get('realName')}/{card.get('idCard')}")
                break
        
        if found:
            print_result("Employee List Refresh", True)
        else:
            print_result("Employee List Refresh", False, "Card not found in list")
    except Exception as e:
        print_result("Employee Check List", False, str(e))

    # 7. Employee: Cancel Card
    if phone_card_id > 0:
        try:
             payload = {
                 "phoneCardId": phone_card_id,
                 "realName": "TestUser",
                 "idCard": "110101199001011234"
             }
             resp = requests.post(f"{BASE_URL}/phone-card/cancel", json=payload, headers=user_headers)
             if resp.status_code == 200:
                 data = resp.json()
                 if data.get('code') == 200:
                     if "成功注销" in data.get('message', ''):
                         print_result("Employee Cancel Card", True, data.get('message'))
                     else:
                         print_result("Employee Cancel Card", True, f"Success but message differs: {data.get('message')}")
                 else:
                     print_result("Employee Cancel Card", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
             else:
                 print_result("Employee Cancel Card", False, f"Status: {resp.status_code}, Text: {resp.text}")
        except Exception as e:
            print_result("Employee Cancel Card", False, str(e))

    # 8. Admin: Cancel Card (Test Permission)
    # Use card_id_2 (which was cancelled by employee, so let's find another or use logic)
    # Actually, we cancelled card_id_2 in step 7.
    # Let's verify card_id_2 status is '已注销'
    try:
        resp_list = requests.get(f"{BASE_URL}/phone-card/list", headers=user_headers)
        found_cancelled = False
        for card in resp_list.json().get('data', []):
            if card['id'] == phone_card_id:
                if card['status'] == '已注销':
                    print_result("Verify Card Status (Cancelled)", True, "Status is '已注销'")
                    found_cancelled = True
                else:
                    print_result("Verify Card Status (Cancelled)", False, f"Status is {card['status']}")
                break
        if not found_cancelled:
             print_result("Verify Card Status (Cancelled)", False, "Card not found in list")
    except Exception as e:
        print_result("Verify Card Status (Cancelled)", False, str(e))

    # Create another card for Admin Cancel test
    try:
        # Create a temp card
        phone_number_temp = f"1390000000{int(time.time()) % 1000 + 5}"
        payload = {"phoneNumber": phone_number_temp, "operator": "CMCC", "status": "AVAILABLE"}
        requests.post(f"{BASE_URL}/pool/add", json=payload, headers=admin_headers)
        
        payload = {
            "phoneNumber": phone_number_temp,
            "packageId": 1,
            "realName": "TestUser",
            "idCard": "110101199001011234"
        }
        requests.post(f"{BASE_URL}/phone-card/open", json=payload, headers=user_headers)
        
        # Find ID
        resp_list = requests.get(f"{BASE_URL}/phone-card/list", headers=user_headers)
        card_id_temp = 0
        for card in resp_list.json().get('data', []):
             if card['phoneNumber'] == phone_number_temp:
                 card_id_temp = card['id']
                 break
        
        if card_id_temp > 0:
            payload = {
                "phoneCardId": card_id_temp,
                "realName": "TestUser",
                "idCard": "110101199001011234"
            }
            resp = requests.post(f"{BASE_URL}/phone-card/cancel", json=payload, headers=admin_headers)
            if resp.status_code == 200:
                data = resp.json()
                if data.get('code') == 200:
                    if "手机卡已成功注销" in data.get('message', ''):
                        print_result("Admin Cancel Card", True, data.get('message'))
                        # Verify status immediately
                        resp_check = requests.get(f"{BASE_URL}/phone-card/list", headers=admin_headers)
                        status_ok = False
                        for c in resp_check.json().get('data', []):
                            if c['id'] == card_id_temp and c['status'] == '已注销':
                                status_ok = True
                                break
                        if status_ok:
                             print_result("Verify Admin Cancel Status", True, "Status updated to '已注销'")
                             
                             # Verify number returned to pool
                             try:
                                 pool_resp = requests.get(f"{BASE_URL}/pool/list?status=available", headers=admin_headers)
                                 pool_data = pool_resp.json().get('data', [])
                                 number_in_pool = False
                                 for p in pool_data:
                                     if p['phoneNumber'] == phone_number_temp and p['status'] == 'available':
                                         number_in_pool = True
                                         break
                                 if number_in_pool:
                                     print_result("Verify Return to Pool", True, "Number is available in pool")
                                 else:
                                     # Try explicit query if list is paginated or filtered differently
                                     # Or just check if we can add it again? No, add checks existence.
                                     # Let's check getAvailable endpoint
                                     avail_resp = requests.get(f"{BASE_URL}/pool/available", headers=admin_headers)
                                     avail_data = avail_resp.json().get('data', [])
                                     for p in avail_data:
                                         if p['phoneNumber'] == phone_number_temp:
                                             number_in_pool = True
                                             break
                                     if number_in_pool:
                                          print_result("Verify Return to Pool", True, "Number is available in pool (from /available)")
                                     else:
                                          print_result("Verify Return to Pool", False, "Number not found in available pool")
                             except Exception as ep:
                                 print_result("Verify Return to Pool", False, str(ep))

                        else:
                             print_result("Verify Admin Cancel Status", False, "Status not updated")
                    else:
                        print_result("Admin Cancel Card", True, f"Success but message differs: {data.get('message')}")
                else:
                    print_result("Admin Cancel Card", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
            else:
                 print_result("Admin Cancel Card", False, f"Status: {resp.status_code}, Text: {resp.text}")
    except Exception as e:
        print_result("Admin Cancel Card", False, str(e))

    # 9. Admin: Change Package (Test Permission)
    # Using card_id_2 from previous step if it wasn't cancelled (but it was cancelled).
    # Need to create NEW card for this test or do it before cancelling.
    # Let's create a 3rd card for Change Package test.
    try:
        phone_number_3 = f"1380000000{int(time.time()) % 1000 + 1}"
        payload = {"phoneNumber": phone_number_3, "operator": "CMCC", "status": "AVAILABLE"}
        requests.post(f"{BASE_URL}/pool/add", json=payload, headers=admin_headers)
        
        payload = {
            "phoneNumber": phone_number_3,
            "packageId": 1,
            "realName": "TestUser",
            "idCard": "110101199001011234"
        }
        resp = requests.post(f"{BASE_URL}/phone-card/open", json=payload, headers=user_headers)
        
        if resp.status_code == 200:
             # Find card ID
             resp_list = requests.get(f"{BASE_URL}/phone-card/list", headers=user_headers)
             card_id_3 = 0
             for card in resp_list.json().get('data', []):
                 if card['phoneNumber'] == phone_number_3:
                     card_id_3 = card['id']
                     break
             
             if card_id_3 > 0:
                 # Admin changes package
                 payload = {
                     "phoneCardId": card_id_3,
                     "packageId": 2
                 }
                 resp = requests.post(f"{BASE_URL}/phone-card/change-package", json=payload, headers=admin_headers)
                 if resp.status_code == 200:
                     data = resp.json()
                     if data.get('code') == 200:
                          if "套餐已成功变更" in data.get('message', ''):
                              print_result("Admin Change Package", True, data.get('message'))
                          else:
                              print_result("Admin Change Package", True, f"Success but message differs: {data.get('message')}")
                     else:
                         print_result("Admin Change Package", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
                 else:
                     print_result("Admin Change Package", False, f"Status: {resp.status_code}, Text: {resp.text}")
             else:
                 print_result("Admin Change Package", False, "Could not find card for change package test")
        else:
            print_result("Admin Change Package", False, "Setup failed")

    except Exception as e:
        print_result("Admin Change Package", False, str(e))

    # 10. Admin: Broadband Apply (Test Permission - if admin can apply for themselves)
    try:
        payload = {
            "address": "Admin Address Test",
            "packageId": 1,
            "realName": "AdminUser",
            "idCard": "110101199001011234"
        }
        resp = requests.post(f"{BASE_URL}/broadband/apply", json=payload, headers=admin_headers)
        if resp.status_code == 200:
            data = resp.json()
            if data.get('code') == 200:
                if "宽带业务已成功办理" in data.get('message', ''):
                    print_result("Admin Broadband Apply", True, data.get('message'))
                else:
                    print_result("Admin Broadband Apply", True, f"Success but message differs: {data.get('message')}")
            else:
                print_result("Admin Broadband Apply", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
        else:
             print_result("Admin Broadband Apply", False, f"Status: {resp.status_code}, Text: {resp.text}")
    except Exception as e:
        print_result("Admin Broadband Apply", False, str(e))

    # 11. Admin: Check Package Change History
    try:
        # We just changed package for card_id_3 from 1 to 2
        # So we expect an entry with oldPackageName="基础套餐" (ID 1) and newPackageName="超值套餐" (ID 2)
        # Note: Package IDs are 1, 2, 3. Names are "基础套餐", "超值套餐", "无限流量套餐"
        
        resp = requests.get(f"{BASE_URL}/report/package", headers=admin_headers)
        if resp.status_code == 200:
            data = resp.json()
            if data.get('code') == 200:
                history = data.get('data', {}).get('changeHistory', [])
                found_history = False
                for item in history:
                    # Check if this is our change
                    # Note: We aliased fields in Mapper, so expect camelCase
                    if item.get('phoneNumber') == phone_number_3:
                        found_history = True
                        # Verify fields
                        if 'username' in item and 'phoneNumber' in item:
                             print_result("Verify History Fields", True, f"Fields present: {item.get('username')}, {item.get('phoneNumber')}")
                        else:
                             print_result("Verify History Fields", False, f"Missing fields. Item: {item}")

                        # Verify package names
                        # ID 1 = 基础套餐, ID 2 = 超值套餐
                        old_pkg = item.get('oldPackageName')
                        new_pkg = item.get('newPackageName')
                        if old_pkg == "基础套餐" and new_pkg == "超值套餐":
                            print_result("Verify Package Change History", True, f"Found correct history: {old_pkg} -> {new_pkg}")
                        else:
                            print_result("Verify Package Change History", False, f"History mismatch: {old_pkg} -> {new_pkg}")
                        break
                if not found_history:
                    print_result("Verify Package Change History", False, f"No history entry found for test number {phone_number_3}. History: {history}")
            else:
                print_result("Verify Package Change History", False, f"Code: {data.get('code')}, Msg: {data.get('message')}")
        else:
             print_result("Verify Package Change History", False, f"Status: {resp.status_code}, Text: {resp.text}")

    except Exception as e:
        print_result("Verify Package Change History", False, str(e))

if __name__ == "__main__":
    test_full_system()
