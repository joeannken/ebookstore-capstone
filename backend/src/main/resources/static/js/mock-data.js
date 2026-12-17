/**
 * E-Bookstore Mock & Embedded Dataset
 * Used for zero-dependency standalone execution and backend API fallback
 */

const MOCK_CATEGORIES = [
    { id: 1, name: "Artificial Intelligence & Data Science", slug: "ai-data-science", iconClass: "fa-brain" },
    { id: 2, name: "Cloud Computing & DevOps", slug: "cloud-devops", iconClass: "fa-cloud" },
    { id: 3, name: "FullStack Software Engineering", slug: "software-engineering", iconClass: "fa-code" },
    { id: 4, name: "Cybersecurity & Privacy", slug: "cybersecurity", iconClass: "fa-shield-halved" },
    { id: 5, name: "Business & Leadership", slug: "business-leadership", iconClass: "fa-briefcase" }
];

const MOCK_BRANDS = [
    { id: 1, name: "O'Reilly Media", code: "OREILLY" },
    { id: 2, name: "Manning Publications", code: "MANNING" },
    { id: 3, name: "Packt Publishing", code: "PACKT" },
    { id: 4, name: "Addison-Wesley Professional", code: "ADDISON" },
    { id: 5, name: "No Starch Press", code: "NOSTARCH" },
    { id: 6, name: "Wiley & Sons", code: "WILEY" }
];

const MOCK_BOOKS = [
    {
        id: 1,
        title: "Designing Machine Learning Systems",
        author: "Chip Huyen",
        isbn: "978-1098107963",
        description: "An iterative process for production-ready applications. Learn to engineer end-to-end ML architectures with continuous deployment, feature stores, monitoring, and data pipelines.",
        price: 44.99,
        rating: 4.85,
        reviewsCount: 342,
        stockQuantity: 35,
        coverImageUrl: "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400&q=80",
        publicationYear: 2022,
        categoryId: 1,
        categoryName: "Artificial Intelligence & Data Science",
        brandId: 1,
        brandName: "O'Reilly Media",
        deliveryEstimateDays: "2-3 Business Days",
        tentativeDeliveryDate: "Dec 19, 2026"
    },
    {
        id: 2,
        title: "Generative AI on AWS & Cloud",
        author: "Chris Fregly & Antje Barth",
        isbn: "978-1098159221",
        description: "Building and scaling generative AI applications using Large Language Models, Foundation Models, and Agentic workflows on enterprise cloud infrastructure.",
        price: 49.99,
        rating: 4.78,
        reviewsCount: 189,
        stockQuantity: 42,
        coverImageUrl: "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&q=80",
        publicationYear: 2024,
        categoryId: 1,
        categoryName: "Artificial Intelligence & Data Science",
        brandId: 1,
        brandName: "O'Reilly Media",
        deliveryEstimateDays: "1-2 Business Days",
        tentativeDeliveryDate: "Dec 18, 2026"
    },
    {
        id: 3,
        title: "Deep Learning with Python (2nd Edition)",
        author: "François Chollet",
        isbn: "978-1617296864",
        description: "Introduces the field of deep learning using the Python language and the powerful Keras library by the creator of Keras himself.",
        price: 54.99,
        rating: 4.90,
        reviewsCount: 520,
        stockQuantity: 28,
        coverImageUrl: "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=400&q=80",
        publicationYear: 2021,
        categoryId: 1,
        categoryName: "Artificial Intelligence & Data Science",
        brandId: 2,
        brandName: "Manning Publications",
        deliveryEstimateDays: "2-3 Business Days",
        tentativeDeliveryDate: "Dec 19, 2026"
    },
    {
        id: 4,
        title: "Cloud Native Spring in Action",
        author: "Thomas Vitale",
        isbn: "978-1617298813",
        description: "Build production-ready, resilient microservices with Spring Boot, Spring Cloud, Docker, Testcontainers, and Kubernetes orchestration.",
        price: 47.95,
        rating: 4.82,
        reviewsCount: 145,
        stockQuantity: 30,
        coverImageUrl: "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=400&q=80",
        publicationYear: 2023,
        categoryId: 2,
        categoryName: "Cloud Computing & DevOps",
        brandId: 2,
        brandName: "Manning Publications",
        deliveryEstimateDays: "1-2 Business Days",
        tentativeDeliveryDate: "Dec 18, 2026"
    },
    {
        id: 5,
        title: "Kubernetes: Up and Running (3rd Edition)",
        author: "Brendan Burns & Kelsey Hightower",
        isbn: "978-1098120290",
        description: "Dive into Kubernetes to learn how to containerize applications, manage microservices at scale, and orchestrate hybrid cloud infrastructure.",
        price: 42.50,
        rating: 4.75,
        reviewsCount: 410,
        stockQuantity: 50,
        coverImageUrl: "https://images.unsplash.com/photo-1607799279861-4dd421887fb3?w=400&q=80",
        publicationYear: 2022,
        categoryId: 2,
        categoryName: "Cloud Computing & DevOps",
        brandId: 1,
        brandName: "O'Reilly Media",
        deliveryEstimateDays: "2-4 Business Days",
        tentativeDeliveryDate: "Dec 20, 2026"
    },
    {
        id: 6,
        title: "Clean Architecture: A Craftsman's Guide",
        author: "Robert C. Martin",
        isbn: "978-0134494164",
        description: "Practical software architecture solutions for universal rules of design, separation of concerns, and robust testable system modules.",
        price: 38.99,
        rating: 4.88,
        reviewsCount: 890,
        stockQuantity: 60,
        coverImageUrl: "https://images.unsplash.com/photo-1532012164546-f432f2e3edd1?w=400&q=80",
        publicationYear: 2018,
        categoryId: 3,
        categoryName: "FullStack Software Engineering",
        brandId: 4,
        brandName: "Addison-Wesley Professional",
        deliveryEstimateDays: "2-3 Business Days",
        tentativeDeliveryDate: "Dec 19, 2026"
    },
    {
        id: 7,
        title: "Designing Data-Intensive Applications",
        author: "Martin Kleppmann",
        isbn: "978-1449373320",
        description: "The big ideas behind reliable, scalable, and maintainable systems covering storage engines, distributed transactions, stream processing, and consensus.",
        price: 48.00,
        rating: 4.95,
        reviewsCount: 1250,
        stockQuantity: 45,
        coverImageUrl: "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400&q=80",
        publicationYear: 2017,
        categoryId: 3,
        categoryName: "FullStack Software Engineering",
        brandId: 1,
        brandName: "O'Reilly Media",
        deliveryEstimateDays: "1-2 Business Days",
        tentativeDeliveryDate: "Dec 18, 2026"
    },
    {
        id: 8,
        title: "FullStack React with TypeScript & Spring Boot",
        author: "Anthony Accomazzo",
        isbn: "978-1987595291",
        description: "Master modern web development with TypeScript, React Hooks, Redux Toolkit, and RESTful Spring Boot microservices.",
        price: 39.99,
        rating: 4.65,
        reviewsCount: 98,
        stockQuantity: 25,
        coverImageUrl: "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=400&q=80",
        publicationYear: 2023,
        categoryId: 3,
        categoryName: "FullStack Software Engineering",
        brandId: 3,
        brandName: "Packt Publishing",
        deliveryEstimateDays: "2-3 Business Days",
        tentativeDeliveryDate: "Dec 19, 2026"
    },
    {
        id: 9,
        title: "Practical Malware Analysis & Reverse Engineering",
        author: "Michael Sikorski",
        isbn: "978-1593272906",
        description: "Hands-on guide to dissecting malicious software, debugging assembly, kernel analysis, and incident response.",
        price: 46.50,
        rating: 4.80,
        reviewsCount: 280,
        stockQuantity: 20,
        coverImageUrl: "https://images.unsplash.com/photo-1563986768609-322da13575f3?w=400&q=80",
        publicationYear: 2012,
        categoryId: 4,
        categoryName: "Cybersecurity & Privacy",
        brandId: 5,
        brandName: "No Starch Press",
        deliveryEstimateDays: "3-5 Business Days",
        tentativeDeliveryDate: "Dec 21, 2026"
    },
    {
        id: 10,
        title: "The Phoenix Project: IT, DevOps & Agile",
        author: "Gene Kim, Kevin Behr, George Spafford",
        isbn: "978-1942788294",
        description: "A classic novel about IT, DevOps, and helping your business win in the fast-paced modern economy.",
        price: 22.95,
        rating: 4.89,
        reviewsCount: 2100,
        stockQuantity: 80,
        coverImageUrl: "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=400&q=80",
        publicationYear: 2018,
        categoryId: 5,
        categoryName: "Business & Leadership",
        brandId: 6,
        brandName: "Wiley & Sons",
        deliveryEstimateDays: "1-2 Business Days",
        tentativeDeliveryDate: "Dec 18, 2026"
    }
];

const MOCK_ADDRESSES = [
    {
        id: 1,
        recipientName: "John Doe",
        streetAddress: "123 Silicon Boulevard, Suite 400",
        city: "San Francisco",
        state: "CA",
        postalCode: "94107",
        country: "United States",
        phone: "+1-415-555-0143",
        isDefault: true
    },
    {
        id: 2,
        recipientName: "John Doe (Office)",
        streetAddress: "500 Tech Park Way, Floor 12",
        city: "Palo Alto",
        state: "CA",
        postalCode: "94301",
        country: "United States",
        phone: "+1-415-555-0143",
        isDefault: false
    }
];

const MOCK_ORDERS = [
    {
        id: 1,
        orderNumber: "ORD-2026-89412",
        orderDate: new Date().toISOString(),
        status: "CONFIRMED",
        subtotal: 89.98,
        discountAmount: 10.00,
        pointsRedeemed: 100,
        taxAmount: 6.40,
        shippingFee: 0.00,
        totalAmount: 86.38,
        transactionId: "TXN-98234-CONF",
        paymentMethod: "CREDIT_CARD",
        canCancel: true,
        hoursRemainingToCancel: 47.9,
        estimatedDeliveryDate: "Dec 19, 2026",
        items: [
            {
                id: 101,
                bookId: 1,
                title: "Designing Machine Learning Systems",
                author: "Chip Huyen",
                unitPrice: 44.99,
                quantity: 1,
                totalPrice: 44.99,
                coverImageUrl: "https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400&q=80",
                deliveryEstimateDays: "2-3 Business Days"
            },
            {
                id: 102,
                bookId: 2,
                title: "Generative AI on AWS & Cloud",
                author: "Chris Fregly & Antje Barth",
                unitPrice: 49.99,
                quantity: 1,
                totalPrice: 49.99,
                coverImageUrl: "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&q=80",
                deliveryEstimateDays: "1-2 Business Days"
            }
        ],
        shippingAddress: {
            recipientName: "John Doe",
            streetAddress: "123 Silicon Boulevard, Suite 400",
            city: "San Francisco",
            state: "CA",
            postalCode: "94107"
        }
    },
    {
        id: 2,
        orderNumber: "ORD-2026-74211",
        orderDate: new Date(Date.now() - 10 * 86400000).toISOString(),
        status: "DELIVERED",
        subtotal: 48.00,
        discountAmount: 0.00,
        pointsRedeemed: 0,
        taxAmount: 3.84,
        shippingFee: 0.00,
        totalAmount: 51.84,
        transactionId: "TXN-54129-PAST",
        paymentMethod: "NET_BANKING",
        canCancel: false,
        hoursRemainingToCancel: 0,
        estimatedDeliveryDate: "Dec 09, 2026",
        items: [
            {
                id: 201,
                bookId: 7,
                title: "Designing Data-Intensive Applications",
                author: "Martin Kleppmann",
                unitPrice: 48.00,
                quantity: 1,
                totalPrice: 48.00,
                coverImageUrl: "https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400&q=80",
                deliveryEstimateDays: "1-2 Business Days"
            }
        ],
        shippingAddress: {
            recipientName: "John Doe",
            streetAddress: "123 Silicon Boulevard, Suite 400",
            city: "San Francisco",
            state: "CA",
            postalCode: "94107"
        }
    }
];
