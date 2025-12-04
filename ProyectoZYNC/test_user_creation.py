import requests
import json

# Test user creation endpoint
def test_user_creation():
    url = "http://localhost:8080/api/usuarios"
    
    # Test data for creating a new user
    user_data = {
        "username": "testuser123",
        "email": "testuser@example.com",
        "password": "password123",
        "bio": "Test user biography"
    }
    
    headers = {
        "Content-Type": "application/json"
    }
    
    try:
        print("Testing user creation...")
        response = requests.post(url, data=json.dumps(user_data), headers=headers)
        
        print(f"Status Code: {response.status_code}")
        print(f"Response: {response.text}")
        
        if response.status_code == 201:
            print("✅ User creation successful!")
            return True
        else:
            print("❌ User creation failed!")
            return False
            
    except requests.exceptions.ConnectionError:
        print("❌ Could not connect to the server. Make sure the application is running on port 8080.")
        return False
    except Exception as e:
        print(f"❌ Error occurred: {e}")
        return False

def test_duplicate_user():
    url = "http://localhost:8080/api/usuarios"
    
    # Test data with same username (should fail)
    user_data = {
        "username": "testuser123",
        "email": "testuser2@example.com",
        "password": "password123"
    }
    
    headers = {
        "Content-Type": "application/json"
    }
    
    try:
        print("\nTesting duplicate username validation...")
        response = requests.post(url, data=json.dumps(user_data), headers=headers)
        
        print(f"Status Code: {response.status_code}")
        print(f"Response: {response.text}")
        
        if response.status_code == 400:
            print("✅ Duplicate username validation working!")
            return True
        else:
            print("❌ Duplicate username validation failed!")
            return False
            
    except Exception as e:
        print(f"❌ Error occurred: {e}")
        return False

if __name__ == "__main__":
    print("=== User Creation API Test ===")
    test_user_creation()
    test_duplicate_user()
