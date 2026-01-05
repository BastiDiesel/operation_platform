
# Base image: Python 3.12 on Apline Linux
FROM python:3.12-alpine

# Set working directory
WORKDIR /app

# Copy requirements file first (Docker layer caching optimization)
COPY requirements.txt .

# Install dependencies
RUN pip install --no-cache-dir -r requirements.txt

# Copy the entire source code
COPY src/ ./src/

# Set Python to run in unbuffered mode
ENV PYTHONUNBUFFERED=1

# Run the worker when the container starts
CMD ["python", "src/main.py"]



