import sys
import os

# 프로젝트 루트 추가
project_root = os.path.abspath(os.path.join(os.path.dirname(__file__), '..'))
if project_root not in sys.path:
    sys.path.insert(0, project_root)

from concurrent import futures
import grpc
import base64
import logging
import time

# Reflection 임포트 추가
from grpc_reflection.v1alpha import reflection

# 서비스 임포트
from object_detect import object_detect_pb2, object_detect_pb2_grpc

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class ObjectDetectServicer(object_detect_pb2_grpc.ObjectDetectServiceServicer):
    def Detect(self, request, context):
        logger.info(f"Spring으로부터 받은 Base64 문자열 길이: {len(request.image_base64)}")
        try:
            image_bytes = base64.b64decode(request.image_base64)
            logger.info(f"디코딩된 이미지 바이트 길이: {len(image_bytes)}")
            return object_detect_pb2.DetectResponse(detected_objects=["cat", "dog"])
        except Exception as e:
            logger.error(f"이미지 처리 오류: {str(e)}")
            context.set_details(f"Error processing image: {str(e)}")
            context.set_code(grpc.StatusCode.INVALID_ARGUMENT)
            raise

def serve():
    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    object_detect_pb2_grpc.add_ObjectDetectServiceServicer_to_server(ObjectDetectServicer(), server)
    
    # Reflection 활성화 추가
    SERVICE_NAMES = (
        'object_detect.ObjectDetectService',  # 서비스 이름 (proto package.service)
        reflection.SERVICE_NAME,
    )
    reflection.enable_server_reflection(SERVICE_NAMES, server)
    
    server.add_insecure_port("[::]:50051")
    server.start()
    logger.info("gRPC 서버 시작 (포트 50051) - Reflection 활성화됨")
    try:
        while True:
            time.sleep(86400)
    except KeyboardInterrupt:
        server.stop(0)

if __name__ == "__main__":
    serve()