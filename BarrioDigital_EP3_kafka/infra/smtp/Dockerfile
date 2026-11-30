FROM python:3.13-alpine
RUN pip install --no-cache-dir aiosmtpd==1.4.6 \
    && adduser -D -u 10001 smtp \
    && mkdir /mail && chown smtp:smtp /mail
COPY server.py /server.py
USER smtp
CMD ["python", "-u", "/server.py"]
