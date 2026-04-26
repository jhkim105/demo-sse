import urllib.request
import threading
import time
import json
import sys

# 테스트 정보 설정
TARGET_URL = "http://localhost/api/stocks/AAPL/stream"
NUM_CONNECTIONS = 100

active_connections = 0
lock = threading.Lock()

def connect_sse(client_id):
    global active_connections
    try:
        req = urllib.request.Request(TARGET_URL)
        # 클라이언트별 구분을 위해 헤더를 임의로 넣을 수도 있습니다 (선택)
        req.add_header('User-Agent', f'Python-Test-Client-{client_id}')
        
        with urllib.request.urlopen(req, timeout=10) as response:
            with lock:
                active_connections += 1
                sys.stdout.write(f"\r연결 진행 중... [성공: {active_connections}/{NUM_CONNECTIONS}]")
                sys.stdout.flush()
                
            # 스트림을 계속 읽으며 커넥션을 무한 유지합니다!
            for line in response:
                decoded = line.decode('utf-8').strip()
                if decoded.startswith("data:"):
                    # 스트리밍이 잘 도착하는지 무시하고 커넥션만 유지
                    pass 
                    
    except Exception as e:
        pass
    finally:
        with lock:
            active_connections -= 1

def start_test():
    print(f"🚀 {NUM_CONNECTIONS}개의 클라이언트가 '{TARGET_URL}'에 SSE 동시 접속을 시도합니다.")
    print("브라우저의 6개 접속 제한 없이, 터미널 환경에서 백엔드 동시 접속(Heartbeat)을 강제로 활성화합니다.\n")
    
    threads = []
    for i in range(NUM_CONNECTIONS):
        t = threading.Thread(target=connect_sse, args=(i,))
        t.daemon = True
        t.start()
        threads.append(t)
        time.sleep(0.01) # 너무 동시에 쏘지 않도록 10ms 여유를 둡니다
        
    print("\n\n✅ 모든 요청 출발 완료! (이제 Docker 로그 창에서 Heartbeat가 100에 육박하는지 확인하세요!)")
    print("종료하시려면 Ctrl+C를 누르세요.\n")
    
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        print("\n\n테스트를 종료합니다.")

if __name__ == "__main__":
    start_test()
