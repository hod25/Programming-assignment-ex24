FROM node:20-alpine

# יצירת ספריית עבודה
WORKDIR /app

# העתקת קבצי ההתקנה (package.json ו-lock)
COPY package*.json ./

# התקנת תלויות
RUN npm install

# העתקת שאר קבצי הפרויקט
COPY . .

# הרצת האפליקציה
CMD ["npm", "start"]
